import {FC, PropsWithChildren} from "react";
import BoxForm from "@/components/BoxForm";

type IUserFormProps<T> = {
    schema?: any,
    defaultValue?: any
}
const UserForm: FC<PropsWithChildren<IUserFormProps<any>>> = BoxForm

export default UserForm;