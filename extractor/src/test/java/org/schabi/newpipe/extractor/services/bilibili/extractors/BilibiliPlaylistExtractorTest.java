package org.schabi.newpipe.extractor.services.bilibili.extractors;

import com.grack.nanojson.JsonObject;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class BilibiliPlaylistExtractorTest {

    @Test
    public void getPlaylistNameFallsBackToBvidForPartitionUrlsWithoutSyntheticMetadata() {
        final String url = "https://api.bilibili.com/x/player/pagelist?bvid=BV1xx411c7mD";

        assertEquals("BV1xx411c7mD",
                BilibiliPlaylistExtractor.getPlaylistName(url, "partition", null));
        assertEquals("BV1xx411c7mD",
                BilibiliPlaylistExtractor.getPartitionMetadataValue(url, "bvid"));
        assertEquals("",
                BilibiliPlaylistExtractor.getPartitionMetadataValue(url, "thumbnail"));
        assertEquals("",
                BilibiliPlaylistExtractor.getPartitionMetadataValue(url, "uploaderName"));
        assertEquals("",
                BilibiliPlaylistExtractor.getPartitionMetadataValue(url, "uploaderAvatar"));
    }

    @Test
    public void getPlaylistNameFallsBackToMetaNameForSeriesUrlsWithoutSyntheticMetadata() {
        final JsonObject meta = new JsonObject();
        meta.put("name", "Season uploads");

        final JsonObject data = new JsonObject();
        data.put("meta", meta);

        final String url = "https://api.bilibili.com/x/polymer/web-space/seasons_archives_list"
                + "?mid=42&season_id=7&page_num=1&page_size=30";

        assertEquals("Season uploads",
                BilibiliPlaylistExtractor.getPlaylistName(url, "seasons_archives", data));
    }
}
