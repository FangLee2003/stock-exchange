import useService from "@/hooks/useService";
import styles from "./tree-ib.module.scss";
import PopupProvider from "@/UI/Popup/PopupProvider";
import PopupField from "@/UI/Popup/PopupField";
import useFormService from "@/hooks/useFormService";
import React, {useMemo, useState} from "react";
import set from "lodash.set";
import Button from "@/UI/Button";
import useTreeIbApi from "@/hooks/useTreeIbApi";
import TreeIbTable from "@/components/User/TreeIb/TreeIbTable";
import BoxForm from "@/components/BoxForm";
import * as yup from "yup";
import useGetStore from "@/hooks/useGetStore";
import {selectUserBasic} from "@/services/reducers/userReducer";
import {TypeRequestIb} from "@/types/enums";

const ItemLink = ({item}: {
    item: any
}) => {
    const {setValue} = useFormService();
    const {translate} = useService();

    const copyAndClose = () => {
        setValue("isOpen", []);
        navigator.clipboard.writeText(item.link);
    }
    return (
        <div className='space-y-3 mt-3'>
            <div className='font-light w-full w-full text-left uppercase'>{translate.treeIb(item.key)}</div>
            <div className={"flex space-x-2"}>
                <input disabled={true} readOnly={true}
                       className='w-full placeholder:text-dark p-2 border border-neutral-200 rounded-md'
                       placeholder={item.link}/>
                <button onClick={copyAndClose} className='w-32 text-white bg-primary py-2 px-3 rounded-md'>
                    {translate.treeIb("copy")}
                </button>
            </div>
        </div>
    )
}
export default function TreeIb() {
    const user = useGetStore(selectUserBasic);
    const {translate} = useService();
    const {getLinkIb, getLinkClient, requestIb} = useTreeIbApi();
    const [loading, setLoading] = useState(false);
    const {callApi, router} = useService();
    const schema = yup.object().shape({
        requestEmail: yup.string(),
    });
    const popup = useMemo(() => {
        if (user?.requestIb !== TypeRequestIb.SUCCESS) {
            return [
                {
                    id: "requestIb",
                    style: "btn--sub-ib",
                    links: []
                },
                {
                    id: "client",
                    style: "btn--client",
                    links: [
                        {
                            key: "popup.2",
                            link: ""
                        },
                    ]
                }
            ]
        }
        return [
            {
                id: "subIb",
                style: "btn--sub-ib",
                links: [
                    {
                        key: "popup.1",
                        link: ""
                    }
                ]
            },
            {
                id: "client",
                style: "btn--client",
                links: [
                    {
                        key: "popup.2",
                        link: ""
                    },
                ]
            }
        ]
    }, [user?.requestIb]);
    const callBefore = async (item: any) => {
        setLoading(true);
        const {status, data, notify} = await callApi(() => {
            // @ts-ignore
            return item.id === 'requestIb' ? requestIb.initiate() : (item.id === "subIb" ? getLinkIb.initiate() : getLinkClient.initiate());
        });
        if (status && item.id !== 'requestIb') {
            const {data: {idParent, idClient}} = data;
            let clone = Object.assign([], popup);
            set(clone, item.id === "subIb" ? "0.links.0.link" : "1.links.0.link", `${window.location.origin}/auth/register?idParent=${idParent}&idClient=${idClient}`);
        } else {
            notify();
        }
        setLoading(false);
    }

    return (
        <div className={styles["tree-ib"]}>
            <div
                className='w-full flex flex-col items-center gap-4 bg-dark mx-auto py-10 px-4 px-[15%] uppercase max_sm:mt-[90px]'>
                <label
                    className='max_sm:text-xs text-[30px] text-white font-bold uppercase my-4'>{translate.treeIb("treeIb")}</label>
                <div className={`w-full grid grid-cols-2 justify-center gap-3`}>
                    {popup.map((item: any, index: number) => {
                        return (
                            <div key={index}>
                                <PopupProvider>
                                    <PopupField id={item.id} className={"popup-center"}
                                                callBeforePopup={() => callBefore(item)}
                                    >
                                        <Button isLoading={loading}
                                                className={styles[item.style]}>{translate.treeIb(item.id)}</Button>
                                        <div
                                            className='bg-white border mx-3 p-4 shadow rounded-md'>
                                            <label
                                                className='mx-auto text-xl text-left font-light'>{translate.treeIb("introBrokerLink")}</label>
                                            {
                                                item.links.map((item: any, index: number) => {
                                                    return (
                                                        <div key={index}>
                                                            <ItemLink item={item}/>
                                                        </div>
                                                    )
                                                })
                                            }
                                        </div>
                                    </PopupField>
                                </PopupProvider>
                            </div>
                        )
                    })}
                </div>
            </div>
            <div className={"mt-5 h-2/3 mx-2"}>
                <BoxForm schema={schema} defaultValue={{requestEmail: ""}}>
                    <TreeIbTable/>
                </BoxForm>
            </div>
        </div>
    )
}
