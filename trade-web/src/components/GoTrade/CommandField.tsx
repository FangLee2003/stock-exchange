import {ReactFCWithChildren} from "@/types";
import useService from "@/hooks/useService";
import useFormService from "@/hooks/useFormService";
import React, {useContext, useEffect, useMemo} from "react";
import {GoTradeContext} from "@/container/GoTrade/context";
import isEmpty from "lodash.isempty";
import {cloneObject, convertTimeStringToTimeStamp} from "@/utils/help";
import omit from "lodash.omit";
import {IMatchCommandGoTrade} from "@/types/goTrade";
import GroupMatchNumberField from "@/components/GoTrade/GroupMatchNumberField";
import Button from "@/UI/Button";

const CommandField: ReactFCWithChildren<{ closeModal?: () => void, text: string, row: any }> = ({
                                                                                                    closeModal,
                                                                                                    row,
                                                                                                    text,
                                                                                                    children
                                                                                                }) => {
    const {translate} = useService();
    const {handleSubmit, formState: {isSubmitting, errors}, setError, clearErrors, values} = useFormService();
    const {socketGoTrade} = useContext(GoTradeContext);
    const submit = (payload: any) => {
        if (isEmpty(errors)) {
            const {price} = cloneObject(payload);
            // @ts-ignore
            closeModal();
            console.log({
                ...(omit(row, ['transAcctId', 'updatedDate', 'type'])),
                'transId': row?.transAcctId || row?.transId,
                'stopLoss': type === IMatchCommandGoTrade.SL ? price : row["stopLoss"],
                'takeProfit': type === IMatchCommandGoTrade.TP ? price : row["takeProfit"],
                'openTime': convertTimeStringToTimeStamp(row?.openTime),
                sideBefore:"Edit"
            });
            try {
                socketGoTrade.send("/ws/private-message", {}, JSON.stringify({
                    ...(omit(row, ['transAcctId', 'updatedDate', 'type'])),
                    'transId': row?.transAcctId || row?.transId,
                    'stopLoss': type === IMatchCommandGoTrade.SL ? price : row["stopLoss"],
                    'takeProfit': type === IMatchCommandGoTrade.TP ? price : row["takeProfit"],
                    'openTime': convertTimeStringToTimeStamp(row?.openTime),
                    sideBefore:"Edit"
                }));
            } catch (e) {
                clearErrors("price")
            }
        }
    }

    const {volume, openPrice, currentPrice, type} = row;

    return (
        <div className={"bg-trade-accent text-white pb-6 rounded-md"}>
            <div className={"flex justify-between items-center  py-2"}>
                <div className={"mx-2"}>{text}</div>
                <div className={"mx-2 cursor-pointer"} onClick={closeModal}><i className="bi bi-x-circle"></i></div>
            </div>
            <hr/>
            {children}
            <div className={"px-2"}>
                <GroupMatchNumberField minCheck={-1}
                                       maxCheck={-1}
                                       name={"price"} type={"number"} amount={volume}/>
            </div>
            <div className={"flex justify-center mt-3"}>
                <Button onClick={closeModal} className={"bg-dark py-1 mx-auto w-28 rounded-sm"}
                        isLoading={isSubmitting}>{translate.form("back")}</Button>
                <Button onClick={handleSubmit(submit)} className={"bg-secondary py-1 mx-auto w-28 rounded-sm"}
                        isLoading={isSubmitting}
                        disabled={!isEmpty(errors) || isSubmitting}>{translate.form("save")}</Button>
            </div>
        </div>
    )
}
export default CommandField;
