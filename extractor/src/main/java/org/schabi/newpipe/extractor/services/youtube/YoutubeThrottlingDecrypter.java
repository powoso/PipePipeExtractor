package org.schabi.newpipe.extractor.services.youtube;

import org.schabi.newpipe.extractor.exceptions.ParsingException;

import javax.annotation.Nonnull;

public final class YoutubeThrottlingDecrypter {
    private YoutubeThrottlingDecrypter() {
    }

    @Nonnull
    public static String apply(@Nonnull final String streamingUrl,
                               @Nonnull final String videoId) throws ParsingException {
        return YoutubeJavaScriptPlayerManager.getUrlWithThrottlingParameterDeobfuscated(
                videoId, streamingUrl);
    }
}
