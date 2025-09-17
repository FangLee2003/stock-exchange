import {toast} from "react-toastify";

export const onCancel = (translate:any) => {
    toast.dismiss();
    toast.warning(translate.notify('cancelMessage'));
}
