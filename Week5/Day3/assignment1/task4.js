function calculateGrade(grade) {
    switch (true) {
        case (grade >= 90): return 'A';
        case (grade >= 75): return 'B';
        case (grade >= 50): return 'C';
        default: return 'F'
    }
}

console.log(calculateGrade(95));
console.log(calculateGrade(86));
console.log(calculateGrade(72));
console.log(calculateGrade(43));