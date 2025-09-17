import React from "react";
import {ColumnDef} from "@tanstack/react-table";
import Badge from "@/UI/Badge";
import Router from "next/router";
import {convertStringToFixed, showCurrency} from "@/utils/help";

export const columns = () => {
    return {
        // Transaction/Group
        groupTransaction: React.useMemo<ColumnDef<any>[]>(
            () => [
                {
                    accessorKey: 'groupName',
                    cell: info => info.getValue(),
                    size: 200
                },
                {
                    accessorKey: 'initialDeposit',
                    cell: info => info.getValue(),
                    size: 200
                },
                {
                    accessorKey: 'type',
                    cell: (info) => {
                        return (
                            <Badge className={`mx-auto px-auto w-20`}
                                   type={info.getValue()}>{`${info.getValue()}`}</Badge>
                        )
                    },
                },
                {
                    accessorKey: 'createdDate',
                    cell: info => info.getValue(),
                },
                {
                    accessorKey: 'updatedDate',
                    cell: info => info.getValue(),
                },
                {
                    accessorKey: 'actiones',
                    cell: info => info.getValue(),
                    header: () => <span></span>,
                    size: 100
                },
            ],
            []
        ),
        accountTransaction: React.useMemo<ColumnDef<any>[]>(
            () => [
                {
                    accessorKey: 'transactionAccount',
                    cell: info => info.getValue(),
                    size: 200
                },
                ...(Router.pathname === "/account-transaction" ? [{
                    accessorKey: 'email',
                    cell: (info: any) => info.getValue(),
                }] : []),
                {
                    accessorKey: 'groupName',
                    cell: info => info.getValue(),
                },
                {
                    accessorKey: 'groupType',
                    cell: (info) => {
                        return (
                            <Badge className={`mx-auto px-auto w-20`}
                                   type={info.getValue()}>{`${info.getValue()}`}</Badge>
                        )
                    },
                },
                {
                    accessorKey: 'leverageCode',
                    cell: info => info.getValue(),
                },
                {
                    accessorKey: 'createdDate',
                    cell: info => info.getValue(),
                },
                {
                    accessorKey: 'updatedDate',
                    cell: info => info.getValue(),
                },
                {
                    accessorKey: 'actiones',
                    cell: info => info.getValue(),
                    header: () => <span></span>,
                    size: 100
                },
            ],
            [Router.pathname]
        ),
        finance: React.useMemo<ColumnDef<any>[]>(
            () => [
                {
                    accessorKey: 'transactionCode',
                    cell: info => info.getValue(),
                },
                {
                    accessorKey: 'transactionAccount',
                    cell: info => info.getValue(),
                    size: 200
                },
                {
                    accessorKey: 'amount',
                    cell: info => showCurrency(info.getValue(), ' $'),
                },
                {
                    accessorKey: 'exchangeAmount',
                    cell: info => showCurrency(info.getValue(), "VNĐ"),
                    size: 200
                },
                {
                    accessorKey: 'exchangeRate',
                    cell: info => info.getValue(),
                },
                {
                    accessorKey: 'type',
                    cell: info => info.getValue(),
                },
                {
                    accessorKey: 'status',
                    cell: (info) => {
                        return (
                            // @ts-ignore
                            <Badge className={`mx-auto w-20`} type={info.getValue()}>
                                {`${info.getValue()}`}
                            </Badge>
                        )
                    },
                },
                {
                    accessorKey: 'createdDate',
                    cell: info => info.getValue(),
                },
                {
                    accessorKey: 'updatedDate',
                    cell: info => info.getValue(),
                },
                {
                    accessorKey: 'actiones',
                    cell: info => info.getValue(),
                    header: () => <span></span>,
                    size: 100
                },
            ],
            []
        ),
        groupSymbol: React.useMemo<ColumnDef<any>[]>(
            () => [
                {
                    accessorKey: 'groupSymbol',
                    cell: info => info.getValue(),
                },
                {
                    accessorKey: 'spreadMin',
                    cell: info => info.getValue(),
                },
                {
                    accessorKey: 'spreadMax',
                    cell: info => info.getValue(),
                },
                {
                    accessorKey: 'createdDate',
                    cell: info => info.getValue(),
                },
                {
                    accessorKey: 'updatedDate',
                    cell: info => info.getValue(),
                },
                {
                    accessorKey: 'actiones',
                    cell: info => info.getValue(),
                    header: () => <span></span>,
                    size: 100
                },
            ],
            []
        ),
        symbol: React.useMemo<ColumnDef<any>[]>(
            () => [
                {
                    accessorKey: 'symbol',
                    cell: info => {
                        return (
                            <span style={{display: 'flex', gap: "10px", alignItems: "center"}}>
                            <div dangerouslySetInnerHTML={{__html: info.row.original.currencyLogoId}}
                                 style={{display: 'inline'}}>
                            </div>
                                {`${info.getValue()}`}
                        </span>
                        )
                    },
                },
                {
                    accessorKey: 'fullName',
                    cell: info => info.getValue(),
                },
                {
                    accessorKey: 'exchange',
                    cell: info => info.getValue(),
                },
                {
                    accessorKey: 'contractSize',
                    cell: info => info.getValue(),
                },
                {
                    accessorKey: 'spread',
                    cell: info => convertStringToFixed(info.getValue()),
                },
                {
                    accessorKey: 'bid',
                    cell: info => convertStringToFixed(info.getValue()),
                },
                {
                    accessorKey: 'ask',
                    cell: info => convertStringToFixed(info.getValue()),
                },
                {
                    accessorKey: 'createdDate',
                    cell: info => info.getValue(),
                },
                {
                    accessorKey: 'actiones',
                    cell: info => info.getValue(),
                    header: () => <span></span>,
                    size: 100
                },
            ],
            []
        ),
        ib: React.useMemo<ColumnDef<any>[]>(
            () => [
                {
                    accessorKey: 'name',
                    cell: info => info.getValue(),
                },
                {
                    accessorKey: 'email',
                    cell: info => info.getValue(),
                },
                {
                    accessorKey: 'requestIb',
                    cell: (info) => {
                        return (
                            <Badge className={`mx-auto px-auto w-20`}
                                   type={info.getValue()}>
                                {`${info.getValue()}`}
                            </Badge>
                        )
                    },
                },
                {
                    accessorKey: 'createdDate',
                    cell: info => info.getValue(),
                },
                {
                    accessorKey: 'updatedDate',
                    cell: info => info.getValue(),
                },
                {
                    accessorKey: 'actiones',
                    cell: info => info.getValue(),
                    header: () => <span></span>,
                    size: 100
                },
            ],
            []
        ),
        master: React.useMemo<ColumnDef<any>[]>(
            () => [
                {
                    accessorKey: 'transactionAccount',
                    cell: info => info.getValue(),
                    size: 200
                },
                {
                    accessorKey: 'name',
                    cell: info => info.getValue(),
                },
                {
                    accessorKey: 'email',
                    cell: info => info.getValue(),
                },
                {
                    accessorKey: 'requestMaster',
                    cell: (info) => {
                        return (
                            <Badge className={`mx-auto px-auto w-20`}
                                   type={info.getValue()}>
                                {`${info.getValue()}`}
                            </Badge>
                        )
                    },
                    size: 200
                },
                {
                    accessorKey: 'createdDate',
                    cell: info => info.getValue(),
                },
                {
                    accessorKey: 'updatedDate',
                    cell: info => info.getValue(),
                },
                {
                    accessorKey: 'actiones',
                    cell: info => info.getValue(),
                    header: () => <span></span>,
                    size: 100
                },
            ],
            []
        ),
        kyc: React.useMemo<ColumnDef<any>[]>(
            () => [
                {
                    accessorKey: 'name',
                    cell: info => info.getValue(),
                },
                {
                    accessorKey: 'email',
                    cell: info => info.getValue(),
                },
                {
                    accessorKey: 'phoneNumber',
                    cell: info => info.getValue(),
                },
                {
                    accessorKey: 'createdDate',
                    cell: info => (
                        <div>
                            {info.row.original.userProfiles[0].createdDate /* Assuming userProfiles always has at least one item */}
                        </div>
                    ),
                },
                {
                    accessorKey: 'updatedDate',
                    cell: info => (
                        <div>
                            {info.row.original.userProfiles[0].updatedDate /* Assuming userProfiles always has at least one item */}
                        </div>
                    ),
                },
                {
                    accessorKey: 'actiones',
                    cell: info => info.getValue(),
                    header: () => <span></span>,
                    size: 100
                },
            ],
            []
        ),
        treeIb: React.useMemo<ColumnDef<any>[]>(
            () =>
                // !isTable ?
                [
                    {
                        accessorKey: 'name',
                        // header: () => <span>{translate.form("name")}</span>,
                        cell: info => info.getValue()
                    },
                    {
                        accessorKey: 'email',
                        // header: () => <span>{translate.form("email")}</span>,
                        cell: info => info.getValue(),
                        size: 90
                    },
                    {
                        accessorKey: 'phone_number',
                        // header: () => <span>{translate.form("phoneNumber")}</span>,
                        cell: info => info.getValue(),
                    },
                    {
                        accessorKey: 'actiones',
                        cell: info => info.getValue(),
                        header: () => <span></span>,
                        size: 40
                    },
                ],
            //     : [
            //     {
            //         accessorKey: 'responsive',
            //         cell: info => {
            //             const {name, email, phone_number} = info.row.original;
            //             return (
            //                 <div className={`p-2 w-full`}>
            //                     <div className={"flex flex-col items-start w-full"}>
            //                         <div className={"flex justify-between w-full"}>
            //                             <label className='font-medium truncate'>{name}</label>
            //                             <label className={"text-normal"}>{phone_number}</label>
            //                         </div>
            //                         <div className={"flex justify-between w-full"}>
            //                             <label className={"text-normal"}>{email}</label>
            //                             <a onClick={() => getData({email: email})}><i
            //                                 className="bi bi-arrow-right"></i></a>
            //                         </div>
            //                     </div>
            //                 </div>
            //             )
            //         },
            //     },
            // ]
            [
                // isTable,
                [Router.pathname]
            ]
        ),
        customer: React.useMemo<ColumnDef<any>[]>(
            () => [
                {
                    accessorKey: 'email',
                    cell: info => info.getValue(),
                },
                {
                    accessorKey: 'name',
                    cell: info => info.getValue(),
                },
                {
                    accessorKey: 'phoneNumber',
                    cell: info => info.getValue(),
                },
                {
                    accessorKey: 'verifyOTP',
                    cell: info => info.getValue() !== null ? `${info.getValue()}`.replace("00:00:00", "") : "",
                },
                {
                    accessorKey: 'status',
                    cell: (info) => {
                        return (
                            <Badge
                                type={info.getValue() === "LOCK" ? "reject" : "pending"}>
                                {`${info.getValue()}`}
                            </Badge>
                        )
                    },
                },
                {
                    accessorKey: 'createdDate',
                    cell: info => info.getValue(),
                },
                {
                    accessorKey: 'updatedDate',
                    cell: info => info.getValue(),
                },
                {
                    accessorKey: 'actiones',
                    cell: info => info.getValue(),
                    header: () => <span></span>,
                    size: 100
                },
            ],
            []
        ),
        openOrder: React.useMemo<ColumnDef<any>[]>(
            () => [
                {
                    accessorKey: 'symbol',
                    cell: info => info.getValue(),
                },
                {
                    accessorKey: 'side',
                    cell: (info) => {
                        return (
                            <Badge className={`mx-auto w-20`}
                                   type={info.getValue() === "BUY" ? "success" : "reject"}>
                                {`${info.getValue()}`}
                            </Badge>
                        )
                    },
                },
                {
                    accessorKey: 'volume',
                    cell: info => convertStringToFixed(info.getValue(), 4),
                    size: 200
                },
                {
                    accessorKey: 'openPrice',
                    cell: info => convertStringToFixed(info.getValue(), 4) + "$"
                },
                // {
                //     accessorKey: 'currentPrice',
                //     cell: info => convertStringToFixed(info.getValue(), 4) + "$"
                // },
                {
                    accessorKey: 'stopLoss',
                    cell: info => convertStringToFixed(info.getValue(), 4)
                },
                {
                    accessorKey: 'takeProfit',
                    cell: info => convertStringToFixed(info.getValue(), 4),
                    // style: (info: any) => info.getValue() <= 0 ? "text-accent" : "text-secondary"
                },
                {
                    accessorKey: 'commission',
                    cell: info => convertStringToFixed(info.getValue(), 4)
                },
                {
                    accessorKey: 'swap',
                    cell: info => convertStringToFixed(info.getValue(), 4)
                },
                {
                    accessorKey: 'profit',
                    cell: (info: any) => <span className={info.getValue() <= 0 ? "text-accent" : "text-secondary"}>
                        {convertStringToFixed(info.getValue(), 4)}
                    </span>,
                    // styles: (info: any) => info.getValue() <= 0 ? "text-accent" : "text-secondary"
                },
                {
                    accessorKey: 'createdDate',
                    cell: info => info.getValue(),
                },
                // {
                //     accessorKey: 'updatedDate',
                //     cell: info => info.getValue(),
                // },
                {
                    accessorKey: 'actiones',
                    cell: info => info.getValue(),
                    header: () => <span></span>,
                    size: 100
                },
            ],
            []
        ),
        pendingOrder: React.useMemo<ColumnDef<any>[]>(
            () => [
                {
                    accessorKey: 'symbol',
                    cell: info => info.getValue(),
                },
                {
                    accessorKey: 'side',
                    cell: (info) => {
                        return (
                            <Badge className={`mx-auto w-20`}
                                   type={info.getValue() === "BUY_LIMIT" ? "success" : "reject"}>
                                {`${info.getValue()}`}
                            </Badge>
                        )
                    },
                },
                {
                    accessorKey: 'volume',
                    cell: info => convertStringToFixed(info.getValue(), 4),
                    size: 200
                },
                {
                    accessorKey: 'openPrice',
                    cell: info => convertStringToFixed(info.getValue(), 4) + "$"
                },
                {
                    accessorKey: 'stopLoss',
                    cell: info => convertStringToFixed(info.getValue(), 4)
                },
                {
                    accessorKey: 'takeProfit',
                    cell: info => convertStringToFixed(info.getValue(), 4),
                    // styles: (info: any) => info.getValue() <= 0 ? "text-accent" : "text-secondary"
                },
                {
                    accessorKey: 'commission',
                    cell: info => convertStringToFixed(info.getValue(), 4)
                },
                {
                    accessorKey: 'swap',
                    cell: info => convertStringToFixed(info.getValue(), 4)
                },
                {
                    accessorKey: 'profit',
                    cell: (info: any) => <span className={info.getValue() <= 0 ? "text-accent" : "text-secondary"}>
                        {convertStringToFixed(info.getValue(), 4)}
                    </span>,
                    // styles: (info: any) => info.getValue() <= 0 ? "text-accent" : "text-secondary"
                },
                {
                    accessorKey: 'createdDate',
                    cell: info => info.getValue(),
                },
                // {
                //     accessorKey: 'updatedDate',
                //     cell: info => info.getValue(),
                // },
                {
                    accessorKey: 'actiones',
                    cell: info => info.getValue(),
                    header: () => <span></span>,
                    size: 100
                },
            ],
            []
        ),
        closedOrder: React.useMemo<ColumnDef<any>[]>(
            () => [
                {
                    accessorKey: 'symbol',
                    cell: info => info.getValue(),
                },
                {
                    accessorKey: 'volume',
                    cell: info => convertStringToFixed(info.getValue(), 4),
                    size: 200
                },
                {
                    accessorKey: 'openPrice',
                    cell: info => convertStringToFixed(info.getValue(), 4) + "$"
                },
                {
                    accessorKey: 'currentPrice',
                    cell: info => convertStringToFixed(info.getValue(), 4) + "$",
                    size: 200
                },
                {
                    accessorKey: 'side',
                    cell: (info) => {
                        return (
                            <Badge className={`mx-auto w-20`}
                                   type={info.getValue()}>
                                {`${info.getValue()}`}
                            </Badge>
                        )
                    },
                },
                {
                    accessorKey: 'createdDate',
                    cell: info => info.getValue(),
                },
                {
                    accessorKey: 'updatedDate',
                    cell: info => info.getValue(),
                },
                {
                    accessorKey: 'actiones',
                    cell: info => info.getValue(),
                    header: () => <span></span>,
                    size: 100
                },
            ],
            []
        ),
        currency: React.useMemo<ColumnDef<any>[]>(
            () => [
                {
                    accessorKey: 'currency',
                    cell: (info) => {
                        return (
                            // @ts-ignore
                            <Badge type={info.getValue()}>{info.getValue()}</Badge>
                        )
                    },
                },
                {
                    accessorKey: 'amount',
                    cell: info => info.getValue(),
                },
                {
                    accessorKey: 'createdDate',
                    cell: info => info.getValue(),
                },
                {
                    accessorKey: 'updatedDate',
                    cell: info => info.getValue(),
                },
                {
                    accessorKey: 'actiones',
                    cell: info => info.getValue(),
                    header: () => <span></span>,
                    size: 100
                },
            ],
            []
        ),
        param: React.useMemo<ColumnDef<any>[]>(
            () => [
                {
                    accessorKey: 'tcmarketKey',
                    cell: info => info.getValue(),
                    size: 200
                },
                {
                    accessorKey: 'tcmarketValue',
                    cell: info => info.getValue(),
                },
                {
                    accessorKey: 'tcmarketDescription',
                    cell: info => info.getValue(),
                },
                {
                    accessorKey: 'createdDate',
                    cell: info => info.getValue(),
                },
                {
                    accessorKey: 'updatedDate',
                    cell: info => info.getValue(),
                },
                {
                    accessorKey: 'actiones',
                    cell: info => info.getValue(),
                    header: () => <span></span>,
                    size: 100
                },
            ],
            []
        ),
    }
}
