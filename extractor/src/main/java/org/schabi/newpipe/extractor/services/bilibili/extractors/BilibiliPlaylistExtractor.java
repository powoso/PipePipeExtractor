package org.schabi.newpipe.extractor.services.bilibili.extractors;

import com.grack.nanojson.JsonArray;
import com.grack.nanojson.JsonObject;
import com.grack.nanojson.JsonParser;
import com.grack.nanojson.JsonParserException;

import org.schabi.newpipe.extractor.InfoItemsCollector;
import org.schabi.newpipe.extractor.Page;
import org.schabi.newpipe.extractor.StreamingService;
import org.schabi.newpipe.extractor.downloader.Downloader;
import org.schabi.newpipe.extractor.exceptions.ExtractionException;
import org.schabi.newpipe.extractor.exceptions.ParsingException;
import org.schabi.newpipe.extractor.linkhandler.ListLinkHandler;
import org.schabi.newpipe.extractor.playlist.PlaylistExtractor;
import org.schabi.newpipe.extractor.services.bilibili.linkHandler.BilibiliChannelLinkHandlerFactory;
import org.schabi.newpipe.extractor.services.bilibili.utils;
import org.schabi.newpipe.extractor.stream.StreamInfoItem;
import org.schabi.newpipe.extractor.stream.StreamInfoItemExtractor;
import org.schabi.newpipe.extractor.stream.StreamInfoItemsCollector;
import org.schabi.newpipe.extractor.utils.Utils;

import java.io.IOException;
import java.net.MalformedURLException;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import static org.schabi.newpipe.extractor.services.bilibili.BilibiliService.*;

public class BilibiliPlaylistExtractor extends PlaylistExtractor {
    public JsonObject data;
    public String type;
    private JsonObject userData;

    public BilibiliPlaylistExtractor(StreamingService service, ListLinkHandler linkHandler) {
        super(service, linkHandler);
    }

    @Nullable
    static String getQueryParameterValue(final String url, final String parameterName) {
        try {
            return Utils.getQueryValue(Utils.stringToURL(url), parameterName);
        } catch (final MalformedURLException e) {
            return null;
        }
    }

    @Nonnull
    static String getPlaylistName(final String url,
                                  @Nullable final String type,
                                  @Nullable final JsonObject data) {
        final String explicitName = getQueryParameterValue(url, "name");
        if (!Utils.isNullOrEmpty(explicitName)) {
            return explicitName;
        }

        if ("partition".equals(type)) {
            final String bvid = getQueryParameterValue(url, "bvid");
            return Utils.isNullOrEmpty(bvid) ? url : bvid;
        }

        if (data != null) {
            final JsonObject meta = data.getObject("meta");
            if (meta != null) {
                final String metaName = meta.getString("name", "");
                if (!Utils.isNullOrEmpty(metaName)) {
                    return metaName;
                }
            }
        }

        final String seriesId = getQueryParameterValue(url, "series_id");
        if (!Utils.isNullOrEmpty(seriesId)) {
            return seriesId;
        }

        final String seasonId = getQueryParameterValue(url, "season_id");
        if (!Utils.isNullOrEmpty(seasonId)) {
            return seasonId;
        }

        return url;
    }

    @Nonnull
    static String getPartitionMetadataValue(final String url, final String parameterName) {
        final String value = getQueryParameterValue(url, parameterName);
        return value == null ? "" : value;
    }

    @Override
    public void onFetchPage(@Nonnull Downloader downloader) throws IOException, ExtractionException {
        try {
            data = JsonParser.object().from(getDownloader().get(getLinkHandler().getUrl(), getHeaders(getOriginalUrl())).responseBody());
            if (getLinkHandler().getUrl().contains(GET_SEASON_ARCHIVES_ARCHIVE_BASE_URL)) {
                type = "seasons_archives";
            } else if (getLinkHandler().getUrl().contains(GET_SERIES_BASE_URL)) {
                type = "series";
            } else if (getLinkHandler().getUrl().contains(GET_PARTITION_URL)) {
                type = "partition";
                return;
            }
            data = data.getObject("data");
            String userResponse = getDownloader().get(QUERY_USER_INFO_URL + utils.getMidFromRecordApiUrl(getLinkHandler().getUrl()), getHeaders(getOriginalUrl())).responseBody();
            userData = JsonParser.object().from(userResponse);
        } catch (JsonParserException e) {
            throw new RuntimeException(e);
        }
    }

    @Nonnull
    @Override
    public String getName() throws ParsingException {
        return getPlaylistName(getLinkHandler().getUrl(), type, data);
    }

    @Nonnull
    @Override
    public InfoItemsPage<StreamInfoItem> getInitialPage() throws IOException, ExtractionException {
        if ("partition".equals(type)) {
            InfoItemsCollector<StreamInfoItem, StreamInfoItemExtractor> collector = new StreamInfoItemsCollector(getServiceId());
            JsonArray relatedArray = data.getArray("data");
            for (int i = 0; i < relatedArray.size(); i++) {
                collector.commit(
                        new BilibiliRelatedInfoItemExtractor(
                                relatedArray.getObject(i),
                                getPartitionMetadataValue(getLinkHandler().getUrl(), "bvid"),
                                getThumbnailUrl(),
                                String.valueOf(i + 1), getUploaderName(), null));
            }
            return new InfoItemsPage<>(collector, null);
        }
        return getPage(new Page(getUrl() + "&username=" + getUploaderName(), getDefaultCookies()));
    }

    @Override
    public InfoItemsPage<StreamInfoItem> getPage(Page page) throws IOException, ExtractionException {
        // Partitions have only 1 page
        type = getLinkHandler().getUrl().contains("seasons_archives") ? "seasons_archives" : "archives";
        try {
            if (!(page.getUrl().contains("pn=1") || page.getUrl().contains("page_num=1"))) {
                data = JsonParser.object().from(getDownloader().get(page.getUrl(), getHeaders(getOriginalUrl())).responseBody()).getObject("data");
            }
        } catch (JsonParserException e) {
            throw new RuntimeException(e);
        }
        JsonArray results = data.getArray("archives");
        if (results.size() == 0) {
            return new InfoItemsPage<>(new StreamInfoItemsCollector(getServiceId()), null);
        }
        final StreamInfoItemsCollector collector = new StreamInfoItemsCollector(getServiceId());
        for (int i = 0; i < results.size(); i++) {
            collector.commit(new BilibiliChannelInfoItemWebAPIExtractor(results.getObject(i), getUploaderName(), getUploaderAvatarUrl()));
        }
        return new InfoItemsPage<>(collector, new Page(utils.getNextPageFromCurrentUrl(page.getUrl(), type.equals("seasons_archives") ? "page_num" : "pn", 1), getDefaultCookies()));
    }

    @Override
    public String getUploaderUrl() throws ParsingException {
        if ("partition".equals(type)) {
            return getPartitionMetadataValue(getLinkHandler().getUrl(), "uploaderUrl");
        }
        return BilibiliChannelLinkHandlerFactory.baseUrl + utils.getMidFromRecordApiUrl(getLinkHandler().getUrl());
    }

    @Override
    public String getUploaderName() throws ParsingException {
        if ("partition".equals(type)) {
            return getPartitionMetadataValue(getLinkHandler().getUrl(), "uploaderName");
        }
        return userData.getObject("data").getObject("card").getString("name");
    }

    @Override
    public String getUploaderAvatarUrl() throws ParsingException {
        if ("partition".equals(type)) {
            return getPartitionMetadataValue(getLinkHandler().getUrl(), "uploaderAvatar");
        }
        return userData.getObject("data").getObject("card").getString("face").replace("http:", "https:");
    }

    @Override
    public boolean isUploaderVerified() throws ParsingException {
        return false;
    }

    @Override
    public long getStreamCount() throws ParsingException {
        if ("partition".equals(type)) {
            return data.getArray("data").size();
        }
        return data.getObject("page").getLong("total");
    }

    @Nonnull
    @Override
    public String getThumbnailUrl() throws ParsingException {
        if ("partition".equals(type)) {
            return getPartitionMetadataValue(getLinkHandler().getUrl(), "thumbnail");
        }
        return data.getObject("meta").getString("cover");
    }
}
