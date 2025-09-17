import get from "lodash.get";

export function generateRandomString(length: number) {
    let result = "";
    const characters =
        "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";

    for (let i = 0; i < length; i++) {
        const randomIndex = Math.floor(Math.random() * characters.length);
        result += String.fromCharCode(characters.charCodeAt(randomIndex));
    }

    return result;
}

export const checkAccepts = (args: any) => {
    return ["00"].includes(get(args, 'responseCode'));
}

export const generatePagination = (total: number, size: number) => {
    let max = total / size > Math.floor(total / size) ? Math.floor(total / size) + 1 : (Math.floor(total / size) - 1);
    const data = [];
    for (let i = 0; i < max; i++) {
        data.push({
            index: i,
            text: `${i + 1} /`,
        });
    }
    return data;
};

export const cloneObject = (value: any) => Object.assign({}, value)


export function takeDecimalNumber(num: number, n: number) {
    //num : số cần xử lý
    //n: số chữ số sau dấu phẩy cần lấy
    let base = 10 ** n;
    let result = Math.round(num * base) / base;
    return result;
}

export function convertTimestampToFormattedDate(timestamp: any) {
    var date = new Date(timestamp);

    var day = date.getDate();
    var month = date.getMonth() + 1;
    var year = date.getFullYear();
    var hours = date.getHours();
    var minutes = date.getMinutes();
    var seconds = date.getSeconds();

    var formattedDate = `${day}/${month}/${year} ${hours}:${minutes}:${seconds}`;

    return formattedDate;
}

export const convertTimeStringToTimeStamp = (dateString: string) => {
    var dateObject = new Date(dateString);
    return dateObject.getTime();
}

export const convertStringToFixed: any = (value: any) => {
    return value ? parseFloat(`${value}`).toFixed(2) : 0
}

export const convertPriceToFixed: any = (value: any) => {
    const tp =value? value.toString().split(".")[1]:"";
    const spl = tp ?(tp.toString().length>4?4:tp.toString().length):2;
    return value ? parseFloat(`${value}`).toFixed(spl) : 0
}

export const sortOrder = (array:any)=> {
    return array.sort((a:any, b:any) => (a.openTime - b.openTime)>0 );
}

export function congVaoPhanThapPhan(soBanDau:number, soCongThem:number) {
    const tp = soBanDau.toString().split(".")[1];
    const spl = (tp && tp.toString().length>2) ?(tp.toString().length>4?4:tp.toString().length):2;
    var ketQua:any = soBanDau + soCongThem*(1/Math.pow(10,spl));
    return parseFloat(ketQua).toFixed(spl);
}

