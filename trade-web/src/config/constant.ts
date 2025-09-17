import {IOrderPosition} from "@/types/goTrade";

export const tabOrder = [
    {
        title: "openOrders",
        type: IOrderPosition.OPEN,
        id: 1,
    },
    {
        title: "pendingOrders",
        type: IOrderPosition.ACTIVE,
        id: 3,
    },
    {
        title: "closedPositions",
        type: IOrderPosition.CLOSE,
        id: 2,
    },
];

export const tabOrderPosition = [
    {
        title: "openOrders",
        type: IOrderPosition.OPEN,
        id: 1,
    },
    {
        title: "pendingOrders",
        type: IOrderPosition.ACTIVE,
        id: 2,
    },
];

export const tabOrderHistory = [
    {
        title: "pendingOrders",
        type: IOrderPosition.ACTIVE,
        id: 1,
    },
    {
        title: "closedPositions",
        type: IOrderPosition.CLOSE,
        id: 2,
    },
];

export const tabSymbol = [
    {
        title: "ALL SYMBOLS",
        id: 0,
    },
    {
        title: "FAVORITES",
        id: 1,
    },
];

export const defaultPagination = {
    page: 0,
    size: 7,
    total: 0
}

export const defaultOrderValue = {value: 0.01, item: {}};
