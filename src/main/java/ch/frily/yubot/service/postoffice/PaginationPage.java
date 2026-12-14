package ch.frily.yubot.service.postoffice;

import java.util.List;

public record PaginationPage<I>(PaginationSection<I> header, List<PaginationSection<I>> sections, PaginationSection<I> footer) {

}
