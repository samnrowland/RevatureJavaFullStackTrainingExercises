export {};

interface LibraryItem {
    id: number;
    title: string;
    author: string;
    copies: number;
    isbn?: string;
}

// Derived types: NewItem, ItemUpdate, ItemSummary, CatalogRecord
type NewItem = Omit<LibraryItem, "id">;
type ItemUpdate = Partial<LibraryItem>;
type ItemSummary = Pick<LibraryItem, "title" | "author">;
type CatalogRecord = Readonly<Required<LibraryItem>>;


// Loan tuple type
type Loan = [itemId : number, borrower : string, days : number];

const inventory: LibraryItem[] = [];
let nextId = 1;

// addItem(), updateItem(), getField()
function addItem(item : NewItem) : LibraryItem {
    const addedBook = {id: nextId++, ...item}
    inventory.push(addedBook);
    return addedBook;
}

function updateItem(id : number, changes : ItemUpdate) : LibraryItem | undefined {
    const index = inventory.findIndex((item) => item.id === id);
    if (index == -1) { return undefined; }

    inventory[index] = {...inventory[index], ...changes};
    return inventory[index];
}

function getField<K extends keyof LibraryItem>(item : LibraryItem, field : K) : LibraryItem[K] {
    return item[field];
}

// Add items and print inventory
addItem({title: "Clean Code", author: "Robert C. Martin", copies: 3});
addItem({title: "Refactoring", author: "Martin Fowler", copies: 2});
console.log("Inventory:");
inventory.forEach(item => { console.log(`${item.id}. ${item.title} by ${item.author} (${item.copies} copies)`) });
console.log();

// Update copies
const updatedBook = updateItem(2, { copies: 5 });
console.log(`Updated copies of "${updatedBook?.title}": ${updatedBook?.copies}`);
console.log();


// Print loans
const loans: Loan[] = [
    [1, "Alice", 28],
    [2, "Bob", 14]
]

loans.forEach(([itemId, borrower, days]) => {
    const title = inventory.find((i) => i.id === itemId)?.title;
    console.log(`${borrower} borrowed "${title}" for ${days} days`);
});
console.log();

// Print a read-only catalog record
function toCatalogRecord(id : number) : CatalogRecord | undefined {
    const index = inventory.findIndex((item) => item.id === id);
    if (index == -1) { return undefined; }

    return {...inventory[index], isbn: inventory[index].isbn ?? "N/A"};
}

const record : CatalogRecord | undefined = toCatalogRecord(1);
if (!(record === undefined)) {
    console.log(`Catalog Record: ${record.id} | ${record.title} | ISBN: ${record.isbn}`);
}