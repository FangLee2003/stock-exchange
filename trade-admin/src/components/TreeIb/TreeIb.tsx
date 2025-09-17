import useService from "@/hooks/useService";
import styles from "./tree-ib.module.scss";
import useFormService from "@/hooks/useFormService";
import React, {useState} from "react";
import set from "lodash.set";
import TreeIbTable from "@/components/TreeIb/TreeIbTable";
import CommonForm from "@/components/CommonForm";
import * as yup from "yup";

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
    const {translate} = useService();
    // const {getLinkIb, getLinkClient} = useTreeIbApi();
    const [loading, setLoading] = useState(false);
    const {callApi, router} = useService();
    const schema = yup.object().shape({
        requestEmail: yup.string(),
    });
    const [popup, setPopup] = useState([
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
    ]);
    const callBefore = async (item: any) => {
        setLoading(true);
        const {status, data,notify} = await callApi(() => {
            // @ts-ignore
            return item.id === "subIb" ? getLinkIb.initiate() : getLinkClient.initiate();
        });
        if (status) {
            const {data: {idParent, idClient}} = data;
            let clone = Object.assign([], popup);
            set(clone, item.id === "subIb" ? "0.links.0.link" : "1.links.0.link", `${window.location.origin}/auth/register?idParent=${idParent}&idClient=${idClient}`);
        }else{
            notify();
        }
        setLoading(false);
    }

    return (
        <div className={styles["tree-ib"]}>
            <div className={"mt-5 h-2/3"}>
                <CommonForm schema={schema} defaultValue={{requestEmail: ""}}>
                    <TreeIbTable/>
                </CommonForm>
            </div>
        </div>
    )
}
