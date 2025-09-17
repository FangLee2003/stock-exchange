import React, {useRef} from "react";
import Popup from "@/components/Common/Popup";
import {ReactFCWithChildren} from "@/types";
import OrderForm from "@/components/GoTrade/Order/OrderForm";
import CommandField from "@/components/GoTrade/CommandField";

const ButtonOpened = (props: any) => {
    return (
        <button
            {...props}
            className={"hover:bg-primary p-[2px]"}
        >
            <i className="bi bi-plus-circle"></i>
        </button>
    );
};


const CommandPopup: ReactFCWithChildren<{ text: string, row: any }> = ({text, row}) => {
    const ref = useRef();
    return (
        <OrderForm row={row}>
            <Popup ref={ref} button={ButtonOpened} contentStyle={{width: 300}}>
                <CommandField row={row} text={text}>
                </CommandField>
            </Popup>
        </OrderForm>
    );
};

export default CommandPopup;
