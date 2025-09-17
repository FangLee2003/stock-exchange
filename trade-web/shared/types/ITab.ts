export type ITabProps = {
    initial: any
}

export type ITabContext<T> = {
    data: T,
    setData: any,
    handleChange: (item: any) => void
}