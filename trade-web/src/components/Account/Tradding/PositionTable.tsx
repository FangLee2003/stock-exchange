import React, {useMemo} from 'react';
import EasyTable from "@/UI/EasyTable/EasyTable";
import TableHeader from "@/Table/TableHeader";
import TableBody from "@/Table/TableBody";
import TableCustomize from "@/Table/TableCustomize";
import useService from "@/hooks/useService";
import {ReactFCWithChildren} from "@/types";
import {baseSlice, selectPagination} from "@/services/reducers/base/baseReducer";
import useGetStore from "@/hooks/useGetStore";
import Button from "@/UI/Button";

const PositionTable: ReactFCWithChildren<{ item: any, columns: any, api: any }> = ({item, columns, api}) => {
    const {router, translate} = useService();
    const {dispatch} = useService();
    const data = baseSlice.getInitialState();
    const {page, size, total} = useGetStore(selectPagination(api.name), null, data.pagination);
    const show = useMemo(() => page < Math.ceil(total / size) - 1, [page, total, size]);
    const changePage = () => {
        dispatch(baseSlice.actions.nextPage({name: api.name}));
    };

    return (
        <form>
            <TableCustomize api={api} body={{transId: `${router?.query.id}`, type: item.type}} columns={columns}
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
                        {translate.form("showMore")}
                    </Button>
                )}
            </div>
        </form>
    );
};

export default PositionTable;
