export {};

class Book {
    title : string;
    author : string;

    constructor(title : string, author : string) {
        this.title = title;
        this.author = author;
    }

    getInfo() : string {
        return `${this.title} by ${this.author}`;
    }
}

const b : Book = new Book("TypeScript Basics", "Asha");
console.log(`1. ${b.getInfo()}`);

class LibraryMember {
    readonly memberId : string;
    private borrowedCount : number = 0;

    constructor(memberId : string) {
        this.memberId = memberId;
    }

    borrow() {
        if (this.borrowedCount >= 3) {
            console.log("Limit reached: you can borrow only 3 books");
            return;
        }
        this.borrowedCount++;
    }

    getBorrowedCount() : number {
        return this.borrowedCount;
    }
}

const libMember : LibraryMember = new LibraryMember("M-101");
libMember.borrow();
libMember.borrow();
libMember.borrow();
libMember.borrow();
console.log(`2. ${libMember.memberId} has borrowed ${libMember.getBorrowedCount()}`);
// libMember.memberId = "M101"; Cannot assign to 'memberId' because it is a read-only property.
// libMember.borrowedCount = 1; Property 'borrowedCount' is private and only accessible within class 'LibraryMember'.

class Laptop {
    public brand : string;
    private price : number;

    constructor(brand : string, price : number) {
        this.brand = brand;
        this.price = price;
    }

    priceAfterDiscount(percent : number) : number {
        return this.price * (1 - percent / 100);
    }
}

const laptop = new Laptop("Dell", 50000);
const discount = 10
console.log(`3. ${laptop.brand} after ${discount}% discount: ${laptop.priceAfterDiscount(discount)}`);

class Result {
    private _score = 0;

    set score(score : number)  {
        if (score < 0 || score > 100) {
            console.log(`Invalid score: ${score}`);
            return;
        }
        this._score = score;
    }

    get grade() : string {
        switch (true) {
            case (this._score > 90): return 'A';
            case (this._score > 75): return 'B';
            case (this._score > 50): return 'C';
            default: return 'F';
        }
    }
}

const res : Result = new Result();
res.score = 120;
res.score = 82;
console.log(`4. Grade: ${res.grade}`);

class IdGenerator {
    static nextId = 1;

    static generate() : string {
        return `EMP-${IdGenerator.nextId++}`
    }
} 

for (let i = 0; i < 3; i++) {
    console.log(`5. ${IdGenerator.generate()}`);
}

class Employee {
    name : string;
    salary : number;

    constructor(name : string, salary : number) {
        this.name = name;
        this.salary = salary;
    }

    describe() : string {
        return `${this.name} earns ₹${this.salary}`;
    }
}

class Manager extends Employee {
    teamSize : number;

    constructor(name : string, salary : number, teamSize : number) {
        super(name, salary);
        this.teamSize = teamSize;
    }

    describe() : string {
        return super.describe() + `and manages ${this.teamSize} people`;
    }
}

const emp : Employee = new Employee("Ravi", 40000);
const manager : Manager = new Manager("Meera", 90000, 5);
console.log(`6. ${emp.describe()}`);
console.log(`6. ${manager.describe()}`);

abstract class Vehicle {
    name : string;

    constructor(name : string) {
        this.name = name;
    }

    abstract wheels() : number;
    
    info() : string {
        return `${this.name} has ${this.wheels()} wheels`;
    }
}

class Car extends Vehicle {
    wheels() : number {
        return 4;
    }
}

class Bike extends Vehicle {
    wheels() : number {
        return 2;
    }
}

const vehicles : Vehicle[] = [new Car("Swift"), new Bike("Pulsar")];
// const v = new Vehicle("Test"); Cannot create an instance of an abstract class.
vehicles.forEach(v => {
    console.log(`7. ${v.info()}`);
});

interface Payable {
    pay(amount : number) : string;
}

class UpiPayment implements Payable {
    UpiID : string;

    constructor(UpiID : string) {
        this.UpiID = UpiID;
    }

    pay(amount: number) : string {
        return `Paid ₹${amount} using UPI (${this.UpiID})`;
    }
}

class CardPayment implements Payable {
    lastFour : number;

    constructor(lastFour : number) {
        this.lastFour = lastFour;
    }

    pay(amount: number) : string {
        return `Paid ₹${amount} using card ending in (${this.lastFour})`;
    }
}

const payments : Payable[] = [new UpiPayment("asha@okbank"), new CardPayment(4321)];
// const v = new Vehicle("Test"); Cannot create an instance of an abstract class.
payments.forEach(p => {
    console.log(`8. ${p.pay(500)}`);
});

// TypeScript uses single inheretance; a child class can only extend one parent class but can implement any number of interfaces. 
// Abstract classes can have defined members and methods, whereas interfaces can't.


