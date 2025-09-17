import '@/styles/globals.scss';
import '@/styles/nprogress.css';
import '@/styles/go-trade.scss';
import '@/styles/pagination.css';
import 'react-loading-skeleton/dist/skeleton.css'
import 'react-toastify/dist/ReactToastify.css';
import 'bootstrap-icons/font/bootstrap-icons.min.css';
import type {AppProps} from 'next/app'
import {I18nextProvider, initReactI18next} from "react-i18next";
import i18n from "i18next";
import {en, vn} from "@/services/translate/translations";
import {ToastContainer} from "react-toastify";
import NProgress from 'nprogress';
import {NextPage} from "next";
import {ReactElement, ReactNode, useEffect, useState} from "react";
import {Inter} from 'next/font/google'
import Router, {useRouter} from "next/router";
import {Provider} from "react-redux";
import {store} from "@/store/makeStore";
import useGetStore from "@/hooks/useGetStore";
import {selectCurrentToken, selectUserBasic} from "@/services/reducers/userReducer";
import {IUserBasic} from "@/types";
import cookies from "js-cookie";
const inter = Inter({subsets: ['latin']});

i18n.use(initReactI18next)
.init({
        lng: "en",
        detection: {
            // order and from where user language should be detected
            order: ['querystring', 'cookie',],
            lookupQuerystring: 'language',
            lookupCookie: 'language',
            caches: ['localStorage', 'cookie'],
        },
        resources: {
            en: {
                translation: en
            },
            vn: {
                translation: vn
            }
        },
        ns: "translation",
        defaultNS: "translation",
        fallbackLng: 'en',
        interpolation: {
            escapeValue: false
        },
        debug: false,
    });

export type INextPageWithLayout = {
    Component: {
        getLayout?: (page: ReactElement) => ReactNode,
        user: {
            token: string | null;
            basic: IUserBasic | null;
        },
        setHidden: void
    },
    getLayout?: (page: ReactElement) => ReactNode,
} & AppProps & any;

const App = ({Component, ...rest}: INextPageWithLayout) => {
    const token = useGetStore(selectCurrentToken);
    const basic = useGetStore(selectUserBasic);

    const getLayout = (Component.getLayout ?? ((page: NextPage) => page));
    const [loading,setLoading] = useState(true);

    useEffect(()=>{
        i18n.changeLanguage(cookies.get("language"));
        setLoading(false);
    },[]);
    return (
        <div className={`${inter.className} body`}>
            <I18nextProvider i18n={i18n}>
                {!loading && getLayout(
                    <Component {...rest} user={{token, basic}}/>
                )}
            </I18nextProvider>
            <ToastContainer
                newestOnTop
                position="top-center"
                limit={1}
                autoClose={2000}
                hideProgressBar={true}
            />
        </div>
    )
}

function MyApp(props: INextPageWithLayout) {
    Router.events.on('routeChangeStart', () => NProgress.start());
    Router.events.on('routeChangeComplete', () => NProgress.done());
    Router.events.on('routeChangeError', () => NProgress.done());

    return (
        <Provider store={store}>
            <App {...props} />
        </Provider>
    )
}

export default MyApp;


