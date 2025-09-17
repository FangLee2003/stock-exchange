import UserAuthWithForgottenPassword from "@/components/Auth/Form/WithForgottenPassword";
import withAuthSync from "@/components/Auth/withAuthSync";
import {INextPageWithLayout} from "@/pages/_app";

const ForgotPassword: INextPageWithLayout = () => {
    return (
        <UserAuthWithForgottenPassword/>
    )
}

export default ForgotPassword;