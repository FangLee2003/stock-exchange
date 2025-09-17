import React, {useEffect, useMemo, useState} from 'react';
import CopyTradingCard from "@/components/Master/CopyTradingCard";
import useService from "@/hooks/useService";
import SelectAccount from "@/components/GoTrade/SelectAccount";
import Button from "@/UI/Button";
import useCopyTradingApi from "@/hooks/useCopyTradingApi";
import get from "lodash.get";
import useFormService from "@/hooks/useFormService";
import {baseSlice, selectPagination} from "@/services/reducers/base/baseReducer";
import useGetStore from "@/hooks/useGetStore";
import isEmpty from "lodash.isempty";
import debounce from "lodash.debounce";
import {ControllerRenderProps} from "react-hook-form/dist/types/controller";
import {SelectField} from "@/Fields/SelectField";
import {InputField} from "@/Fields/InputField";
import {toast} from "react-toastify";
import SelectMaster from "@/components/Master/SelectMaster";

const MasterHome = () => {
    const {translate, dispatch, callApi, router} = useService();
    const {searchMaster, requestMaster} = useCopyTradingApi();
    const {reset, handleSubmit, values, formState: {isLoading}} = useFormService();
    const submit = async (payload: any) => {
        const {data, notify, status} = await callApi(() => requestMaster.initiate({transTranId: values["transTranId"]}))
        notify();
    }

    // const baseData = baseSlice.getInitialState();
    // const {page, size, total} = useGetStore(selectPagination(searchMaster.name), null, baseData.pagination);
    // const show = useMemo(() => page < Math.ceil(total / size) - 1, [page, total, size]);
    const [listData, setListData] = useState([]);
    const [size, setSize] = useState(10);

    // @ts-ignore
    const {data, refetch} = searchMaster.useQuery(
        {input: router.query?.requestEmail ? router.query?.requestEmail : "", page: 0, size: size});

    useEffect(() => {
        if (data) {
            setListData(get(data, 'list') || []);
        }
    }, [data, router.query?.requestEmail]);

    const show = data?.total > size

    const showMore = async () => {
        await setSize(size + 10);
        refetch();
    };

    const getData = async (payload: any) => {
        await router.push(`/copy-trading?requestEmail=${payload.email}`)
        refetch();
    };

    return (
        <div className="w-full flex flex-col items-center gap-4 p-2 md:p-10">
            <label className="text-3xl font-bold text-primary">{translate.master("tradingCopy")}</label>
            <label className="pb-2 text-sm text-secondary border-b-2 border-secondary">
                {translate.master("subtitle")}
            </label>
            <div className="w-full flex justify-center gap-2">
                <div
                    className="w-2/3 bg-white hidden md:flex flex-col justify-center p-4 text-lg text-dark text-center font-semibold rounded">
                    <label className="">{translate.master("socialTrading")}</label>
                    <div className={"flex request-master justify-between mt-1"}>
                        <div className={"w-[calc(100%-110px)]"}>
                            <SelectMaster name={"transTranId"}/>
                        </div>
                        <Button onClick={handleSubmit(submit)} isLoading={false}
                                className={"w-24 p-1 text-primary border border-primary rounded-[5px]"}>{translate.form("request")}</Button>
                    </div>
                </div>
                <form onSubmit={handleSubmit(getData)}
                      className="w-full md:w-1/3 flex flex-col bg-white text-t-normal rounded gap-1 p-6">
                    <label className="font-semibold">{translate.form("email")}</label>
                    <div className={`flex items-center `}>
                        <InputField
                            parentClassName={"w-full"}
                            className={"w-full h-full focus-visible:outline-none shadow-sm border p-2 rounded-md"}
                            name={"email"}
                            placeholder="Enter email or transaction account"
                            // required={true}
                        />
                        <Button type={"submit"} isLoading={isLoading}
                                className={"w-1/3 bg-primary h-full md:h-auto py-1 lg:py-2 rounded-md text-xs lg:text-sm text-white"}>
                            {translate.form("search")}
                        </Button>
                    </div>
                </form>
            </div>
            <div className="w-full grid grid-cols-1 md:grid-cols-2 xl:grid-cols-3 gap-4">
                {listData && listData.map((item: any, index: number) => {
                    return (
                        <CopyTradingCard key={index} item={item}/>
                    )
                })}
            </div>
            <div className={"flex justify-center my-3"}>
                {show && (
                    <Button onClick={showMore} type={"button"} isLoading={false}
                            className={"border border-primary p-2 rounded-md text-primary"}>
                        {translate.form("showMore")}
                    </Button>
                )}
            </div>
        </div>
    );
};

export default MasterHome;
