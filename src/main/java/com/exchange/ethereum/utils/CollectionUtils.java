package com.exchange.ethereum.utils;

import java.util.List;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public class CollectionUtils {

    public static <T> Stream<List<T>> partition(List<T> list, int chunkSize) {
        return IntStream.rangeClosed(0, list.size() - 1).filter((idx) -> idx % chunkSize == 0).mapToObj((idx) -> list.subList(idx, Math.min(idx + chunkSize, list.size())));
    }
}
