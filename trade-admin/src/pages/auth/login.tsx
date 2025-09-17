import AuthFormWithLogin from "@/components/Auth/Form/WithLogin";
import {INextPageWithLayout} from "@/pages/_app";

const Login: INextPageWithLayout | any = () => {
    return (
        <AuthFormWithLogin/>
    )
}

export default Login;
