import React from "react";
import Button from "@/UI/Button";
import CommonForm from "@/components/CommonForm";
import * as yup from "yup";
import useService from "@/hooks/useService";
import useFormService from "@/hooks/useFormService";
import {onCancel} from "@/utils/notify";
import {toast} from "react-toastify";

const ConfirmForm = ({message, onConfirm, onCancel,children}: any) => {
    const {handleSubmit} = useFormService();
    return (
        <div>
            <p className={`text-dark text-center text-xl font-bold mb-4`}>{message}</p>
            <div className={`w-full grid grid-cols-2 justify-between gap-2`}>
                <div className={"col-span-2"}>{children}</div>
                <Button type={"button"} className={`w-full text-white bg-primary rounded p-2`} isLoading={false}
                        onClick={handleSubmit(onConfirm)}>Confirm</Button>
                <Button type={"button"} className={`w-full text-accent bg-transparent border border-accent rounded p-2`}
                        isLoading={false}
                        onClick={onCancel}>Cancel</Button>
            </div>
        </div>
    );
};

const ConfirmToast = ({message, onConfirm, children, isValidate = false,updateSchema}: any) => {
    const {translate} = useService();
    const v ={
        reason: yup
            .string()
            .required(translate.validate("required")),
    };
    const schema = updateSchema?updateSchema:yup.object().shape(isValidate ?v:{});
    const confirm = async (payload:any)=>{
        toast.dismiss();
        await onConfirm(payload);
    };
    const cancel = ()=>{
        onCancel(translate);
    };

    return (
        <CommonForm schema={schema} defaultValue={{reason:""}}>
            <ConfirmForm message={message ||translate.notify("confirmMessage")} onConfirm={confirm} onCancel={cancel} children={children}/>
        </CommonForm>
    );
};
export default ConfirmToast;
