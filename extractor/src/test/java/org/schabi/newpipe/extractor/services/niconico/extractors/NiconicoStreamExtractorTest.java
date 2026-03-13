package org.schabi.newpipe.extractor.services.niconico.extractors;

import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class NiconicoStreamExtractorTest {

    @Test
    public void getAudioPlaylistUrlsReturnsEmptyListWhenAudioRenditionsAreMissing() {
        final Map<String, List<String>> streamSources = new HashMap<>();
        streamSources.put("video", Collections.singletonList("https://example.com/video.m3u8"));

        assertTrue(NiconicoStreamExtractor.getAudioPlaylistUrls(streamSources).isEmpty());
    }

    @Test
    public void getAudioPlaylistUrlsReturnsExistingAudioRenditions() {
        final List<String> audioSources =
                Collections.singletonList("https://example.com/audio.m3u8");
        final Map<String, List<String>> streamSources = new HashMap<>();
        streamSources.put("audio", audioSources);

        assertEquals(audioSources, NiconicoStreamExtractor.getAudioPlaylistUrls(streamSources));
    }
}
