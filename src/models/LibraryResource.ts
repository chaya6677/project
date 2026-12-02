import { ResourceStatus, ResourceType, SerializedResource } from './types';

/**
 * Abstract base class mirroring Java's LibraryResource.
 * Concrete subclasses implement polymorphic loan periods, fine rates, and details.
 */
export abstract class LibraryResource {
  private _resourceId: string;
  private _title: string;
  private _author: string;
  private _publicationYear: number;
  private _category: string;
  private _status: ResourceStatus;

  protected constructor(
    resourceId: string,
    title: string,
    author: string,
    publicationYear: number,
    category: string,
    status: ResourceStatus = ResourceStatus.AVAILABLE,
  ) {
    this._resourceId = resourceId;
    this._title = title;
    this._author = author;
    this._publicationYear = publicationYear;
    this._category = category;
    this._status = status;
  }

  get resourceId(): string {
    return this._resourceId;
  }
  get title(): string {
    return this._title;
  }
  get author(): string {
    return this._author;
  }
  get publicationYear(): number {
    return this._publicationYear;
  }
  get category(): string {
    return this._category;
  }
  get status(): ResourceStatus {
    return this._status;
  }
  set status(value: ResourceStatus) {
    this._status = value;
  }

  abstract getResourceType(): ResourceType;
  abstract getTypeLabel(): string;
  abstract getCategoryDetails(): string;
  abstract getLoanPeriodDays(): number;
  abstract getDailyFineRate(): number;
  abstract toPlainObject(): SerializedResource;
}

export class Book extends LibraryResource {
  constructor(
    resourceId: string,
    title: string,
    author: string,
    publicationYear: number,
    category: string,
    status: ResourceStatus,
    public readonly isbn: string,
    public readonly publisher: string,
    public readonly pageCount: number,
  ) {
    super(resourceId, title, author, publicationYear, category, status);
  }

  getResourceType(): ResourceType {
    return ResourceType.BOOK;
  }
  getTypeLabel(): string {
    return 'Book';
  }
  getCategoryDetails(): string {
    return `ISBN: ${this.isbn} · Publisher: ${this.publisher} · ${this.pageCount} pages`;
  }
  getLoanPeriodDays(): number {
    return 14;
  }
  getDailyFineRate(): number {
    return 1.5;
  }
  toPlainObject(): SerializedResource {
    return {
      type: ResourceType.BOOK,
      resourceId: this.resourceId,
      title: this.title,
      author: this.author,
      publicationYear: this.publicationYear,
      category: this.category,
      status: this.status,
      isbn: this.isbn,
      publisher: this.publisher,
      pageCount: this.pageCount,
    };
  }
}

export class Journal extends LibraryResource {
  constructor(
    resourceId: string,
    title: string,
    author: string,
    publicationYear: number,
    category: string,
    status: ResourceStatus,
    public readonly issn: string,
    public readonly volume: number,
    public readonly issueNumber: number,
    public readonly fieldOfStudy: string,
  ) {
    super(resourceId, title, author, publicationYear, category, status);
  }

  getResourceType(): ResourceType {
    return ResourceType.JOURNAL;
  }
  getTypeLabel(): string {
    return 'Journal';
  }
  getCategoryDetails(): string {
    return `ISSN: ${this.issn} · Vol. ${this.volume}, No. ${this.issueNumber} · Field: ${this.fieldOfStudy}`;
  }
  getLoanPeriodDays(): number {
    return 7;
  }
  getDailyFineRate(): number {
    return 2.5;
  }
  toPlainObject(): SerializedResource {
    return {
      type: ResourceType.JOURNAL,
      resourceId: this.resourceId,
      title: this.title,
      author: this.author,
      publicationYear: this.publicationYear,
      category: this.category,
      status: this.status,
      issn: this.issn,
      volume: this.volume,
      issueNumber: this.issueNumber,
      fieldOfStudy: this.fieldOfStudy,
    };
  }
}

export class Magazine extends LibraryResource {
  constructor(
    resourceId: string,
    title: string,
    author: string,
    publicationYear: number,
    category: string,
    status: ResourceStatus,
    public readonly issueMonth: string,
    public readonly frequency: string,
    public readonly editor: string,
  ) {
    super(resourceId, title, author, publicationYear, category, status);
  }

  getResourceType(): ResourceType {
    return ResourceType.MAGAZINE;
  }
  getTypeLabel(): string {
    return 'Magazine';
  }
  getCategoryDetails(): string {
    return `Issue: ${this.issueMonth} · Frequency: ${this.frequency} · Editor: ${this.editor}`;
  }
  getLoanPeriodDays(): number {
    return 5;
  }
  getDailyFineRate(): number {
    return 1.0;
  }
  toPlainObject(): SerializedResource {
    return {
      type: ResourceType.MAGAZINE,
      resourceId: this.resourceId,
      title: this.title,
      author: this.author,
      publicationYear: this.publicationYear,
      category: this.category,
      status: this.status,
      issueMonth: this.issueMonth,
      frequency: this.frequency,
      editor: this.editor,
    };
  }
}

export function deserializeResource(raw: SerializedResource): LibraryResource {
  switch (raw.type) {
    case ResourceType.BOOK:
      return new Book(
        raw.resourceId,
        raw.title,
        raw.author,
        raw.publicationYear,
        raw.category,
        raw.status,
        raw.isbn,
        raw.publisher,
        raw.pageCount,
      );
    case ResourceType.JOURNAL:
      return new Journal(
        raw.resourceId,
        raw.title,
        raw.author,
        raw.publicationYear,
        raw.category,
        raw.status,
        raw.issn,
        raw.volume,
        raw.issueNumber,
        raw.fieldOfStudy,
      );
    case ResourceType.MAGAZINE:
      return new Magazine(
        raw.resourceId,
        raw.title,
        raw.author,
        raw.publicationYear,
        raw.category,
        raw.status,
        raw.issueMonth,
        raw.frequency,
        raw.editor,
      );
  }
}
