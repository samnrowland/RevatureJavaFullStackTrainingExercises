function sumOfArrayElements(arr) {
    return arr.reduce((a, b) => a + b);
}

function maxElement(arr) {
    return arr.sort((a, b) => b - a).shift()
}

function evenElements(arr) {
    return arr.filter(n => n % 2 == 0);
}

console.log(sumOfArrayElements([1, 2, 3, 4]));
console.log(maxElement([5, 15, 20, 10]));
console.log(evenElements([1, 4, 6, 7]));
