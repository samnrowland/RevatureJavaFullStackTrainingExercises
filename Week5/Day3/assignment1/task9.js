class Student {
    constructor(name, rollNo, marks) {
        this.name = name;
        this.rollNo = rollNo;
        this.marks = marks;
    }

    getAverage() {
        return this.marks.reduce((a, b) => a + b) / this.marks.length;
    }
}

let student = new Student("Luke", 1, [78, 83, 85]);
console.log(student.getAverage());