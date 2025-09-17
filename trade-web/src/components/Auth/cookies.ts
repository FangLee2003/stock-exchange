import cookies from "js-cookie";

export const setCookie = (name: string, value: string) => {
    cookies.set(name, value)
}

export const removeCookie = (name: string) => {
    cookies.remove(name)
}

export const getCookie = (name: string) => {
    // @ts-ignore
    cookies.set(name)
}
