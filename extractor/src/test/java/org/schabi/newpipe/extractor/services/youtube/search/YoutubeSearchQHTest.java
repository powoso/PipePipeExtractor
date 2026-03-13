package org.schabi.newpipe.extractor.services.youtube.search;

import org.junit.jupiter.api.Test;
import org.schabi.newpipe.extractor.search.filter.Filter;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.schabi.newpipe.extractor.ServiceList.YouTube;
import static org.schabi.newpipe.extractor.search.filter.Filter.ITEM_IDENTIFIER_UNKNOWN;
import static org.schabi.newpipe.extractor.services.SearchFilterTestUtils.availableContentFilterNames;
import static org.schabi.newpipe.extractor.services.SearchFilterTestUtils.singleContentFilterByName;
import static org.schabi.newpipe.extractor.services.youtube.linkHandler.YoutubeSearchQueryHandlerFactory.CHANNELS;
import static org.schabi.newpipe.extractor.services.youtube.linkHandler.YoutubeSearchQueryHandlerFactory.MUSIC_SONGS;
import static org.schabi.newpipe.extractor.services.youtube.linkHandler.YoutubeSearchQueryHandlerFactory.MUSIC_ARTISTS;
import static org.schabi.newpipe.extractor.services.youtube.linkHandler.YoutubeSearchQueryHandlerFactory.MUSIC_ALBUMS;
import static org.schabi.newpipe.extractor.services.youtube.linkHandler.YoutubeSearchQueryHandlerFactory.MUSIC_PLAYLISTS;
import static org.schabi.newpipe.extractor.services.youtube.linkHandler.YoutubeSearchQueryHandlerFactory.MUSIC_VIDEOS;
import static org.schabi.newpipe.extractor.services.youtube.linkHandler.YoutubeSearchQueryHandlerFactory.PLAYLISTS;
import static org.schabi.newpipe.extractor.services.youtube.linkHandler.YoutubeSearchQueryHandlerFactory.VIDEOS;
import static org.schabi.newpipe.extractor.utils.Utils.EMPTY_STRING;

public class YoutubeSearchQHTest {

    @Test
    public void testRegularValues() throws Exception {
        assertEquals("https://www.youtube.com/results?search_query=asdf", YouTube.getSearchQHFactory().fromQuery("asdf").getUrl());
        assertEquals("https://www.youtube.com/results?search_query=hans", YouTube.getSearchQHFactory().fromQuery("hans").getUrl());
        assertEquals("https://www.youtube.com/results?search_query=Poifj%26jaijf", YouTube.getSearchQHFactory().fromQuery("Poifj&jaijf").getUrl());
        assertEquals("https://www.youtube.com/results?search_query=G%C3%BCl%C3%BCm", YouTube.getSearchQHFactory().fromQuery("Gülüm").getUrl());
        assertEquals("https://www.youtube.com/results?search_query=%3Fj%24%29H%C2%A7B", YouTube.getSearchQHFactory().fromQuery("?j$)H§B").getUrl());

        assertEquals("https://music.youtube.com/search?q=asdf", YouTube.getSearchQHFactory()
                .fromQuery("asdf", singleContentFilterByName(YouTube.getSearchQHFactory(),
                        MUSIC_SONGS), null).getUrl());
        assertEquals("https://music.youtube.com/search?q=hans", YouTube.getSearchQHFactory()
                .fromQuery("hans", singleContentFilterByName(YouTube.getSearchQHFactory(),
                        MUSIC_SONGS), null).getUrl());
        assertEquals("https://music.youtube.com/search?q=Poifj%26jaijf", YouTube.getSearchQHFactory()
                .fromQuery("Poifj&jaijf", singleContentFilterByName(YouTube.getSearchQHFactory(),
                        MUSIC_SONGS), null).getUrl());
        assertEquals("https://music.youtube.com/search?q=G%C3%BCl%C3%BCm", YouTube.getSearchQHFactory()
                .fromQuery("Gülüm", singleContentFilterByName(YouTube.getSearchQHFactory(),
                        MUSIC_SONGS), null).getUrl());
        assertEquals("https://music.youtube.com/search?q=%3Fj%24%29H%C2%A7B",
                YouTube.getSearchQHFactory().fromQuery("?j$)H§B",
                        singleContentFilterByName(YouTube.getSearchQHFactory(),
                                MUSIC_SONGS), null).getUrl());
    }

    @Test
    public void testGetContentFilter() throws Exception {
        assertEquals(VIDEOS, YouTube.getSearchQHFactory()
                .fromQuery(EMPTY_STRING, singleContentFilterByName(YouTube.getSearchQHFactory(),
                        VIDEOS), null).getContentFilters().get(0).getName());
        assertEquals(CHANNELS, YouTube.getSearchQHFactory()
                .fromQuery("asdf", singleContentFilterByName(YouTube.getSearchQHFactory(),
                        CHANNELS), null).getContentFilters().get(0).getName());

        assertEquals(MUSIC_SONGS, YouTube.getSearchQHFactory()
                .fromQuery("asdf", singleContentFilterByName(YouTube.getSearchQHFactory(),
                        MUSIC_SONGS), null).getContentFilters().get(0).getName());
    }

    @Test
    public void testWithContentfilter() throws Exception {
        assertEquals("https://www.youtube.com/results?search_query=asdf&sp=EgIQAQ%253D%253D", YouTube.getSearchQHFactory()
                .fromQuery("asdf", singleContentFilterByName(YouTube.getSearchQHFactory(),
                        VIDEOS), null).getUrl());
        assertEquals("https://www.youtube.com/results?search_query=asdf&sp=EgIQAg%253D%253D", YouTube.getSearchQHFactory()
                .fromQuery("asdf", singleContentFilterByName(YouTube.getSearchQHFactory(),
                        CHANNELS), null).getUrl());
        assertEquals("https://www.youtube.com/results?search_query=asdf&sp=EgIQAw%253D%253D", YouTube.getSearchQHFactory()
                .fromQuery("asdf", singleContentFilterByName(YouTube.getSearchQHFactory(),
                        PLAYLISTS), null).getUrl());
        assertThrows(RuntimeException.class, () -> YouTube.getSearchQHFactory()
                .fromQuery("asdf", Collections.singletonList(
                        new org.schabi.newpipe.extractor.search.filter.FilterItem(
                                ITEM_IDENTIFIER_UNKNOWN, "fjiijie")), null).getUrl());

        assertEquals("https://music.youtube.com/search?q=asdf", YouTube.getSearchQHFactory()
                .fromQuery("asdf", singleContentFilterByName(YouTube.getSearchQHFactory(),
                        MUSIC_SONGS), null).getUrl());
    }

    @Test
    public void testGetAvailableContentFilter() {
        final java.util.List<String> contentFilterNames =
                availableContentFilterNames(YouTube.getSearchQHFactory());
        assertEquals(9, contentFilterNames.size());
        assertEquals(VIDEOS, contentFilterNames.get(1));
        assertEquals(CHANNELS, contentFilterNames.get(2));
        assertEquals(PLAYLISTS, contentFilterNames.get(3));
        assertEquals(MUSIC_SONGS, contentFilterNames.get(4));
        assertEquals(MUSIC_VIDEOS, contentFilterNames.get(5));
        assertEquals(MUSIC_ALBUMS, contentFilterNames.get(6));
        assertEquals(MUSIC_PLAYLISTS, contentFilterNames.get(7));
        assertEquals(MUSIC_ARTISTS, contentFilterNames.get(8));
    }

    @Test
    public void testGetAvailableSortFilter() {
        // TODO evermind-zz final String[] contentFilter = YouTube.getSearchQHFactory().getAvailableSortFilter();
        // TODO evermind-zz assertEquals(0, contentFilter.length);
    }
}
