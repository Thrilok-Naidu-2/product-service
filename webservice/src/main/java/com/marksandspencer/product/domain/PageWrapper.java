package com.marksandspencer.product.domain;

/**
 * Created by b8280463 on 02/05/2017.
 */


		import org.springframework.data.domain.Page;

		import java.util.ArrayList;
		import java.util.List;

public class PageWrapper<T> {
	public static final int MAX_PAGE_ITEM_DISPLAY = 5;
	public static final int START_NUMBER = 0;
	private Page<T> page;
	private List<PageItem> items;
	private int currentNumber;
	private String url;

	public String getUrl() {
		return url;
	}

	public void setUrl(final String url) {
		this.url = url;
	}

	public PageWrapper(final Page<T> page, final String url) {
		this.page = page;
		this.url = url;
		items = new ArrayList<PageItem>();

		currentNumber = page.getNumber();

		final int start;
		final int size;
		if (page.getTotalPages() <= MAX_PAGE_ITEM_DISPLAY){
			start = START_NUMBER;
			size = page.getTotalPages();
		} else {
			if (currentNumber <= MAX_PAGE_ITEM_DISPLAY - MAX_PAGE_ITEM_DISPLAY / 2) {
				start = START_NUMBER;
				size = MAX_PAGE_ITEM_DISPLAY;
			} else if (currentNumber >= page.getTotalPages() - MAX_PAGE_ITEM_DISPLAY / 2){
				start = page.getTotalPages() - MAX_PAGE_ITEM_DISPLAY;
				size = MAX_PAGE_ITEM_DISPLAY;
			} else {
				start = currentNumber - MAX_PAGE_ITEM_DISPLAY / 2;
				size = MAX_PAGE_ITEM_DISPLAY;
			}
		}

		for (int i = 0; i< size; i++) {
			items.add(new PageItem(start + i, (start + i) == currentNumber));
		}
	}

	public List<PageItem> getItems(){
		return items;
	}

	public int getNumber(){
		return currentNumber;
	}

	public List<T> getContent(){
		return page.getContent();
	}

	public int getSize(){
		return page.getSize();
	}

	public int getTotalPages(){
		return page.getTotalPages();
	}

	public boolean isFirstPage(){
		return page.isFirst();
	}

	public boolean isLastPage(){
		return page.isLast();
	}

	public boolean isHasPreviousPage(){
		return page.hasPrevious();
	}

	public boolean isHasNextPage(){
		return page.hasNext();
	}

	public class PageItem {
		private int number;
		private boolean current;
		public PageItem(final int number, boolean current) {
			this.number = number;
			this.current = current;
		}

		public int getNumber(){
			return this.number;
		}

		public boolean isCurrent(){
			return this.current;
		}
	}
}
