export interface PageResponse<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
}

/** Page size used when loading lookup/select options that need the full set. */
export const LOOKUP_PAGE_SIZE = 1000;
