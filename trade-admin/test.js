function createPaginationArray(inputArray, currentIndex) {
    const indexRange = [currentIndex - 1, currentIndex, currentIndex + 1];
    const paginationArray = [];

    for (const index of indexRange) {
        if (index >= 0 && index < inputArray.length) {
            paginationArray.push(inputArray[index]);
        }
    }

    return paginationArray;
}

const inputArray = [
    {
        "index": 0,
        "text": "1 /"
    },
    {
        "index": 1,
        "text": "2 /"
    },
    {
        "index": 2,
        "text": "3 /"
    },
    {
        "index": 3,
        "text": "4 /"
    },
    {
        "index": 4,
        "text": "5 /"
    },
    {
        "index": 5,
        "text": "6 /"
    },
    {
        "index": 6,
        "text": "7 /"
    },
    {
        "index": 7,
        "text": "8 /"
    },
    {
        "index": 8,
        "text": "9 /"
    },
    {
        "index": 9,
        "text": "10 /"
    },
    {
        "index": 10,
        "text": "11 /"
    },
    {
        "index": 11,
        "text": "12 /"
    },
    {
        "index": 12,
        "text": "13 /"
    },
    {
        "index": 13,
        "text": "14 /"
    },
    {
        "index": 14,
        "text": "15 /"
    },
    {
        "index": 15,
        "text": "16 /"
    },
    {
        "index": 16,
        "text": "17 /"
    },
    {
        "index": 17,
        "text": "18 /"
    },
    {
        "index": 18,
        "text": "19 /"
    },
    {
        "index": 19,
        "text": "20 /"
    },
    {
        "index": 20,
        "text": "21 /"
    }
];

const currentIndex = 0; // Thay đổi index hiện tại ở đây

const paginationArray = createPaginationArray(inputArray, currentIndex);
console.log(paginationArray);