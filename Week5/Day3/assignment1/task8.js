function countVowels(str) {
    vowels = str.split("").filter(c => "AEIOUaeiou".indexOf(c) >= 0);
    return vowels.length;
} 

console.log(countVowels("Hello, World!"));