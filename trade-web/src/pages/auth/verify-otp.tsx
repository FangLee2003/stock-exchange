import AuthFormWithVerifyOTP from "@/components/Auth/Form/WithVerifyOTP";
import {INextPageWithLayout} from "@/pages/_app";

const VerifyOTP: INextPageWithLayout = () => {
    return (
        <AuthFormWithVerifyOTP/>
    )
}

// VerifyOTP.getInitialProps = async (ctx: NextPageContext) => {
//     if (ctx.req?.headers["referer"]) {
//         const regex = /login|register/g;
//         const checkerParams = ctx.query.hasOwnProperty("email") && ctx.query.verifyOTP === 'true';
//         if (!regex.test(ctx.req?.headers["referer"]) || !checkerParams) {
//             await redirectWithCtx(ctx, '/')
//         }
//     }
// }

export default VerifyOTP;