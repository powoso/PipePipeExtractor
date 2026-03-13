package org.schabi.newpipe.extractor.services;

import org.schabi.newpipe.extractor.linkhandler.SearchQueryHandlerFactory;
import org.schabi.newpipe.extractor.search.filter.Filter;
import org.schabi.newpipe.extractor.search.filter.FilterGroup;
import org.schabi.newpipe.extractor.search.filter.FilterItem;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class SearchFilterTestUtils {
    private SearchFilterTestUtils() {
    }

    public static FilterItem contentFilterByName(final SearchQueryHandlerFactory factory,
                                                 final String filterName) {
        return filterItemByName(factory.getAvailableContentFilter(), filterName, "content");
    }

    public static FilterItem sortFilterByName(final SearchQueryHandlerFactory factory,
                                              final String filterName) {
        return filterItemByName(factory.getAvailableSortFilter(), filterName, "sort");
    }

    public static List<FilterItem> singleContentFilterByName(
            final SearchQueryHandlerFactory factory,
            final String filterName) {
        return Collections.singletonList(contentFilterByName(factory, filterName));
    }

    public static List<FilterItem> singleSortFilterByName(
            final SearchQueryHandlerFactory factory,
            final String filterName) {
        return Collections.singletonList(sortFilterByName(factory, filterName));
    }

    public static List<String> availableContentFilterNames(final SearchQueryHandlerFactory factory) {
        return availableFilterNames(factory.getAvailableContentFilter());
    }

    public static List<String> availableSortFilterNames(final SearchQueryHandlerFactory factory) {
        return availableFilterNames(factory.getAvailableSortFilter());
    }

    private static FilterItem filterItemByName(final Filter filter,
                                               final String filterName,
                                               final String filterType) {
        if (filter == null || filter.getFilterGroups() == null) {
            throw new IllegalArgumentException("No " + filterType + " filters available");
        }

        for (final FilterGroup group : filter.getFilterGroups()) {
            if (group == null || group.filterItems == null) {
                continue;
            }
            for (final FilterItem item : group.filterItems) {
                if (item != null && matchesFilterName(item.getName(), filterName)) {
                    return item;
                }
            }
        }

        throw new IllegalArgumentException("Unknown " + filterType + " filter: " + filterName);
    }

    private static List<String> availableFilterNames(final Filter filter) {
        final List<String> filterNames = new ArrayList<>();
        if (filter == null || filter.getFilterGroups() == null) {
            return filterNames;
        }

        for (final FilterGroup group : filter.getFilterGroups()) {
            if (group == null || group.filterItems == null) {
                continue;
            }
            for (final FilterItem item : group.filterItems) {
                if (item != null) {
                    filterNames.add(item.getName());
                }
            }
        }

        return filterNames;
    }

    private static boolean matchesFilterName(final String actualName, final String requestedName) {
        return actualName.equals(requestedName) || actualName.equalsIgnoreCase(requestedName);
    }
}
