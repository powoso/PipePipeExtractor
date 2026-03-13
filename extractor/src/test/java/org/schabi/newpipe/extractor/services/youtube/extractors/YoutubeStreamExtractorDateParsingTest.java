package org.schabi.newpipe.extractor.services.youtube.extractors;

import org.junit.jupiter.api.Test;
import org.schabi.newpipe.extractor.localization.Localization;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class YoutubeStreamExtractorDateParsingTest {

    @Test
    public void parseAbsoluteUploadDateParsesEnglishDates() {
        assertEquals(LocalDate.of(2020, 2, 21),
                YoutubeStreamExtractor.parseAbsoluteUploadDate("21 Feb 2020",
                        Localization.fromLocalizationCode("en-GB")));
    }

    @Test
    public void parseAbsoluteUploadDateParsesPremieredDates() {
        assertEquals(LocalDate.of(2020, 2, 21),
                YoutubeStreamExtractor.parseAbsoluteUploadDate("Premiered on 21 Feb 2020",
                        Localization.fromLocalizationCode("en-GB")));
    }

    @Test
    public void parseAbsoluteUploadDateParsesLocalizedMonthAbbreviationsWithPeriods() {
        assertEquals(LocalDate.of(2020, 2, 21),
                YoutubeStreamExtractor.parseAbsoluteUploadDate("21 Feb. 2020",
                        Localization.fromLocalizationCode("de-DE")));
    }
}
