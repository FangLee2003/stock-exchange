import get from "lodash.get";
import {format} from "currency-formatter";
import {toast} from "react-toastify";
import ConfirmToast from "@/UI/Popup/ConfirmToast";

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

export function snakeToCamel(str: string) {
    return str.replace(/-([a-z])/g, function (match, letter) {
        return letter.toUpperCase();
    });
}

export const cloneObject = (value: any) => Object.assign({}, value)

export const convertNullToEmpty = (value: any, strings: any, array: any) => {
    let newValue: any = cloneObject(value);
    strings.forEach((item: any) => {
        newValue[item] = newValue[item] === null ? "" : newValue[item];
    });
    array.forEach((item: any) => {
        newValue[item] = newValue[item] === null ? [] : newValue[item];
    });
    return newValue;
}

export const showCurrency = (value: any, unit?: string) => {
    return format(value, {
        symbol: unit ? unit : 'VNĐ',
        decimal: '*',
        thousand: '.',
        precision: 0,
        format: '%v %s' // %s is the symbol and %v is the value
    })
}

export const handleConfirm = (onConfirmAccept: any) => {
    toast(
        <ConfirmToast
            onConfirm={onConfirmAccept}
        />,
        {
            autoClose: false,
            position: toast.POSITION.TOP_CENTER,
            updateId: generateRandomString(5)
        })
}

export const handleConfirmWithForm = (onConfirmAccept: any, children: React.ReactElement | React.ReactElement[], schema?: any, isValidate?: boolean) => {
    const id = generateRandomString(5);
    toast(
        <ConfirmToast
            updateSchema={schema}
            onConfirm={onConfirmAccept}
            // isValidate={isValidate}
        >{
            children
        }</ConfirmToast>,
        {
            autoClose: false,
            position: toast.POSITION.TOP_CENTER,
            updateId: id,
        });
}

export const convertStringToFixed: any = (value: any, digit?: any) => {
    return value ? parseFloat(`${value}`).toFixed(digit ? digit : 2) : 0
}