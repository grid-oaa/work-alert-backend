package com.workalert.backend.common;

import java.util.List;

/**
 * 分页结果
 * @param <T> 泛型参数
 */
public class PageResult<T> {
  private List<T> items;
  private int page;
  private int size;
  private long total;

  public PageResult(List<T> items, int page, int size, long total) {
    this.items = items;
    this.page = page;
    this.size = size;
    this.total = total;
  }

  public List<T> getItems() {
    return items;
  }

  public int getPage() {
    return page;
  }

  public int getSize() {
    return size;
  }

  public long getTotal() {
    return total;
  }
}
