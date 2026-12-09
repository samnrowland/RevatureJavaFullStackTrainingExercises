function maxOfThree(n1, n2, n3) {
    if (n1 >= n2 && n1 >= n3) {
        return n1;
    } else if (n2 >= n1 && n2 >= n3) {
        return n2;
    } else {
        return n3;
    }
}

console.log(maxOfThree(6, 4, 2));
console.log(maxOfThree(5, 15, 10));
console.log(maxOfThree(10, 20, 30));
console.log(maxOfThree(8, 8, 16));