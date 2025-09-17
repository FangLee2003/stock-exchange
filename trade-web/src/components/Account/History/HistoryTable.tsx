import React, {useMemo} from 'react';
import useService from "@/hooks/useService";
import useAccountApi from "@/hooks/useAccountApi";
import {ColumnDef} from "@tanstack/react-table";
import TableCustomize from "@/Table/TableCustomize";
import EasyTable from "@/UI/EasyTable/EasyTable";
import TableHeader from "@/Table/TableHeader";
import TableBody from "@/Table/TableBody";
import useScreen from "@/hooks/useScreen";
import Button from "@/UI/Button";
import {baseSlice, selectPagination} from "@/services/reducers/base/baseReducer";
import useGetStore from "@/hooks/useGetStore";

const HistoryTable = () => {
    const {router,translate} = useService();
    const {getListPaymentHistory} = useAccountApi();
    const {isTable} = useScreen();
    const {dispatch} = useService();

    const columns = React.useMemo<ColumnDef<any>[]>(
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
                                className={`${status.includes("APPROVE") ? "text-secondary" :status.includes("PENDING") ?"text-accent": "text-yellow-400"}`}>{status}</label>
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
    const data = baseSlice.getInitialState();
    const {page, size, total} = useGetStore(selectPagination(getListPaymentHistory.name),null,data.pagination);
    const show = useMemo(() => page < Math.ceil(total / size) - 1, [page, total, size])
    const changePage = () => {
        dispatch(baseSlice.actions.nextPage({name:getListPaymentHistory.name}));
    }

    return (
        <form>
            <TableCustomize api={getListPaymentHistory} body={{transId: `${router?.query.id}`}} columns={columns}
                           isFooter={false}
                           options={{skip: !router?.query.id}}
                           height={300}>
                <EasyTable className={"table w-full"} table={{}}>
                    <TableHeader/>
                    <TableBody/>
                </EasyTable>
            </TableCustomize>
            <div className={"flex justify-center my-3"}>
                {show && (
                    <Button onClick={changePage} type={"button"} isLoading={false}
                            className={"border border-primary p-2 rounded-md text-primary"}>
                        Show More
                    </Button>
                )}
            </div>
        </form>
    );
};

export default HistoryTable;
