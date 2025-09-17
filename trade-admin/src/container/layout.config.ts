export const sideBarOptions = [
    {
        key: "dashboard",
        router: "/",
        icon: "<i class=\"bi bi-boxes\"></i>",
        children: [],
    },
    {
        key: "finance",
        router: "/finance",
        icon: "<i class=\"bi bi-cash\"></i>",
        children: [
            {
                key: "deposit",
                router: "/deposit",
                icon: "<i class=\"bi bi-cash\"></i>",
                children: [],
            },
            {
                key: "withdraw",
                router: "/withdraw",
                icon: "<i class=\"bi bi-cash\"></i>",
                children: [],
            },
            {
                key: "reject",
                router: "/reject",
                icon: "<i class=\"bi bi-cash\"></i>",
                children: [],
            },
        ],
    },
    {
        key: "customer",
        router: "/customer",
        icon: "<i class=\"bi bi-person-video\"></i>",
        children: [],
    },
    {
        key: "accountTransaction",
        router: "/account-transaction",
        icon: "<i class=\"bi bi-person-gear\"></i>",
        children: [],
    },
    {
        key: "groupTransaction",
        router: "/group-transaction",
        icon: "<i class=\"bi bi-cash-stack\"></i>",
        children: [],
    },
    {
        key: "kyc",
        router: "/verify-kyc",
        icon: "<i class=\"bi bi-person-bounding-box\"></i>",
        children: [],
    },
    {
        key: "master",
        router: "/master",
        icon: "<i class=\"bi bi-star\"></i>",
        children: [],
    },
    {
        key: "ib",
        router: "/",
        icon: "<i class=\"bi bi-person\"></i>",
        children: [
            {
                key: "verifyIb",
                router: "/ib",
                icon: "<i class=\"bi bi-person-add\"></i>",
                children: [],
            },
            {
                key: "treeIb",
                router: "/tree-ib",
                icon: "<i class=\"bi bi-diagram-3\"></i>",
                children: [],
            }
        ],
    },
    {
        key: "symbol",
        router: "/symbol",
        icon: "<i class=\"bi bi-ticket\"></i>",
        children: [],
    },
    {
        key: "groupSymbol",
        router: "/group-symbol",
        icon: "<i class=\"bi bi-ticket-detailed\"></i>",
        children: [],
    },
    {
        key: "order",
        router: "/order",
        icon: "<i class=\"bi bi-bag\"></i>",
        children: [
            {
                key: "openOrder",
                router: "/open",
                icon: "<i class=\"bi bi-bag-check\"></i>",
                children: []
            },
            {
                key: "pendingOrder",
                router: "/pending",
                icon: "<i class=\"bi bi-bag-dash\"></i>",
                children: [],
            },
            {
                key: "closedOrder",
                router: "/closed",
                icon: "<i class=\"bi bi-bag-x\"></i>",
                children: [],
            },
        ],
    },
    {
        key: "settingBank",
        router: "/setting-bank",
        icon: "<i class=\"bi bi-bank\"></i>",
        children: [],
    },
    {
        key: "settingCurrency",
        router: "/setting-currency",
        icon: "<i class=\"bi bi-coin\"></i>",
        children: [],
    },
    {
        key: "param",
        router: "/param",
        icon: "<i class=\"bi bi-wrench\"></i>",
        children: [],
    },
]
