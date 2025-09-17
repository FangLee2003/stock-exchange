import React from 'react';
import useService from "@/hooks/useService";
import ReactTab from "@/UI/Tab/ReactTab";
import TabTitle from "@/UI/Tab/Title";
import TabPanel from "@/UI/Tab/Panel";
import useAccountApi from "@/hooks/useAccountApi";
import useScreen from "@/hooks/useScreen";
import {ColumnDef} from "@tanstack/react-table";
import PositionTable from "@/components/Account/Tradding/PositionTable";

const TradingTable = () => {
    const {router, translate} = useService();
    const {getListLedgers, getListOpenPosition, getListClosePosition, getListActivePosition} = useAccountApi();
    const {isTable} = useScreen();
    const columnLedgers = React.useMemo<ColumnDef<any>[]>(
        () => !isTable ? [
            {
                accessorKey: 'date',
                header: () => <span>{translate.user('account.date')}</span>,
                cell: info => {
                    const {amount, date, type, status} = info.row.original;
                    return (
                        <div className={"column"}>
                            <img src={amount.includes("+") ? "/up.png" : "/down.png"} className='h-4 w-auto'
                                 alt="Down arrow"/>
                            <label>{date}</label>
                        </div>
                    )
                }
            },
            {
                accessorKey: 'paymentType',
                header: () => <span>{translate.user('account.paymentType')}</span>,
                size: 90
            },
            {
                accessorKey: 'amount',
                header: () => <span>{translate.user('account.amount')}</span>,
                cell: info => {
                    const {amount, date, type, status} = info.row.original;
                    return (
                        <div className={"column"}>
                            <label>{amount}</label>
                        </div>
                    )
                }
            },
            {
                accessorKey: 'status',
                header: () => <span>{translate.user('account.status')}</span>,
                cell: info => {
                    const {amount, date, type, status} = info.row.original;
                    return (
                        <div>
                            <label
                                className={`${status.includes("APPROVE") ? "text-secondary" : status.includes("PENDING") ? "text-accent" : "text-yellow-400"}`}>{status}</label>
                        </div>
                    )
                }
            },
        ] : [
            {
                accessorKey: 'responsive',
                cell: info => {
                    const {amount, date, type, status} = info.row.original;
                    return (
                        <div className={`p-2 w-full`}>
                            <div className={"flex justify-between items-center"}>
                                <div className={"flex items-center space-x-2"}>
                                    <img src={amount.includes("+") ? "/up.png" : "/down.png"} className='h-4 w-auto'
                                         alt="Down arrow"/>
                                    <div className={"flex flex-col items-start"}>
                                        <label className='text-normal truncate'>{date}</label>
                                        <label className={"font-medium"}>{type}</label>
                                        <label
                                            className={`${status.includes("APPROVE") ? "text-secondary" : "text-accent"}`}>{status}</label>
                                    </div>
                                </div>
                                <div>
                                    {amount}
                                </div>
                            </div>
                        </div>
                    )
                },
            },
        ],
        [isTable]
    );
    const columns = React.useMemo<ColumnDef<any>[]>(
        () => !isTable ? [
            {
                accessorKey: 'id',
                header: () => <span>{translate.user('account.id')}</span>,
            },
            {
                accessorKey: 'createdDate',
                header: () => <span>{translate.user('account.createdDate')}</span>,
            },
            {
                accessorKey: 'side',
                header: () => <span>{translate.user('account.side')}</span>,
                cell: info => {
                    const {side} = info.row.original;
                    return (
                        <div>
                            <label
                                className={`${side.includes("BUY") ? "text-secondary" : "text-accent"}`}>{side}</label>
                        </div>
                    )
                }
            },
            {
                accessorKey: 'volume',
                header: () => <span>{translate.user('account.volume')}</span>,
            },
            {
                accessorKey: 'symbol',
                header: () => <span>{translate.user('account.symbol')}</span>,
            },
            {
                accessorKey: 'openPrice',
                header: () => <span>{translate.user('account.openPrice')}</span>,
            },
            {
                accessorKey: 'stopLoss',
                header: () => <span>{translate.user('account.stopLoss')}</span>,
            },
            {
                accessorKey: 'takeProfit',
                header: () => <span>{translate.user('account.takeProfit')}</span>,
            },
        ] : [
            {
                accessorKey: 'responsive',
                cell: info => {
                    const {
                        id,
                        transAcctId,
                        symbol,
                        volume,
                        side,
                        openPrice,
                        currentPrice,
                        stopLoss,
                        takeProfit,
                        swap,
                        commission,
                        profit,
                        activationPrice,
                        openTime,
                        closeTime,
                        reason,
                        createdDate,
                        updatedDate
                    } = info.row.original;
                    return (
                        <div className={`p-2 w-full`}>
                            <div className={"flex justify-between items-center"}>
                                <div className={"flex items-center space-x-2"}>
                                    <div className={"flex flex-col items-start space-y-2"}>
                                        <div className={"flex space-x-1.5"}>
                                            <label
                                                className={`text-white truncate badge ${side.includes("BUY") ? "bg-secondary" : "bg-accent"}`}>{side}</label>
                                            <label className={"font-medium"}>{symbol}</label>
                                        </div>
                                        <div>
                                            <div>{id}</div>
                                        </div>
                                        <div className={"flex flex-col items-start"}>
                                            <div className={"font-bold"}>{translate.user('account.date')}</div>
                                            <div>{createdDate}</div>
                                        </div>
                                        <div className={"flex flex-col items-start"}>
                                            <div className={"font-bold"}>{translate.user('account.volume')}</div>
                                            <div>{volume}</div>
                                        </div>
                                        <div className={"flex flex-col items-start"}>
                                            <div className={"font-bold"}>{translate.user('account.openPrice')}</div>
                                            <div>{openPrice}</div>
                                        </div>
                                    </div>
                                </div>
                                <div className={"space-y-2"}>
                                    <div className={"flex flex-col"}>
                                        <div className={"font-bold"}>SL</div>
                                        <div>{stopLoss}</div>
                                    </div>
                                    <div className={"flex flex-col"}>
                                        <div className={"font-bold"}>TP</div>
                                        <div>{takeProfit}</div>
                                    </div>
                                </div>
                            </div>
                        </div>
                    )
                },
            },
        ],
        [isTable]
    );
    const footer_tab = [
        {
            title: "closedPositions",
            type: "CLOSE",
            id: 1,
        },
        {
            title: "openOrders",
            type: "OPEN",
            id: 2,
        },
        {
            title: "activeOrders",
            type: "ACTIVE",
            id: 3,
        },
        {
            title: "ledgers",
            type: "",
            id: 4,
        },
    ];

    return (
        <ReactTab initial={footer_tab[0]}>
            <div className={"h-auto"}>
                <div className="pt-3 flex items-center justify-center">
                    <nav className="flex border-gray-300 ">
                        {footer_tab.map((item: any, index: number) => {
                            return (
                                <TabTitle key={index} title={translate.user(`account.${item.title}`)} item={item}
                                          className={"p-1 max_md:px-2 text-center max_xs:text-xs text-sm border-b-2 sm:w-40 uppercase"}
                                          style={{color: "gray"}}
                                          classNameActive={"border-primary text-black"}/>
                            )
                        })}
                    </nav>
                </div>
            </div>
            <div className={"my-4 min-h-[300px]"}>
                <TabPanel item={footer_tab[0]}>
                    <PositionTable api={getListClosePosition} item={footer_tab[0]} columns={columns}/>
                </TabPanel>
                <TabPanel item={footer_tab[1]}>
                    <PositionTable api={getListOpenPosition} item={footer_tab[1]} columns={columns}/>
                </TabPanel>
                <TabPanel item={footer_tab[2]}>
                    <PositionTable api={getListActivePosition} item={footer_tab[2]} columns={columns}/>
                </TabPanel>
                <TabPanel item={footer_tab[3]}>
                    <PositionTable api={getListLedgers} item={footer_tab[1]} columns={columnLedgers}/>
                </TabPanel>
            </div>
        </ReactTab>
    );
};

export default TradingTable;
