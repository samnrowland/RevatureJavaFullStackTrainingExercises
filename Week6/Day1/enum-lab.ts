export {};

enum Direction {
    Up,
    Down,
    Left,
    Right
}

console.log(`1. ${Direction.Up} ${Direction.Down} ${Direction.Left} ${Direction.Right}`);

enum Priority {
    Low = 1,
    Medium,
    High
}

enum HttpStatus {
    OK = 200,
    NotFound = 404,
    Server = 500
}

console.log(`2. ${Priority.Low} ${Priority.Medium} ${Priority.High} | ${HttpStatus.NotFound}`);

console.log(`3. ${Direction[2]}`);
console.log(`3. Saved value 3 means: ${Priority[3]}`);

function isUrgent(priority : Priority) : boolean {
    return priority >= Priority.High;
}

// console.log(`${isUrgent("High")}`); Argument of type '"High"' is not assignable to parameter of type 'Priority'
console.log(`4. ${isUrgent(Priority.Low)} ${isUrgent(Priority.High)}`);

enum OrderStatus {
    Pending = "PENDING",
    Shipped = "SHIPPED",
    Delivered = "DELIVERED"
}

let status : OrderStatus = OrderStatus.Pending;
status = OrderStatus.Shipped;
// status = "SHIPPED"; Type '"SHIPPED"' is not assignable to type 'OrderStatus'.
console.log(`5. ${status}`);

function getMessage(s : OrderStatus) : String {
    switch (s) {
        case OrderStatus.Pending: return "Your order is being prepared";
        case OrderStatus.Shipped: return "Your order is on the way";
        case OrderStatus.Delivered: return "Your order has arrived";
    }
}

console.log(`6. ${getMessage(OrderStatus.Shipped)}`);

console.log(`7. ${Object.values(OrderStatus)}`);
console.log(`7. ${Object.keys(Direction)}`);
console.log(`7. ${Object.keys(Direction).filter((k) => isNaN(Number(k)))}`);

function toOrderStatus(input : String) : OrderStatus | undefined {
    switch (input) {
        case "PENDING": return OrderStatus.Pending;
        case "SHIPPED": return OrderStatus.Shipped;
        case "DELIVERED": return OrderStatus.Delivered;
        default: return undefined;
    }
}

console.log(`8. ${toOrderStatus("DELIVERED")} ${toOrderStatus("LOST")}`);

// Numeric enums can be indexed and their values compared. 
// String enums can be used to associate a key with a longer string. This can be useful for printing logs or statuses as well as sending and receiving responses to API calls. 
// Enums with strings are also more readable that numerics.
