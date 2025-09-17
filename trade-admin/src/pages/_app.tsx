import '@/styles/globals.scss';
import '@/styles/nprogress.css';
import '@/styles/form.scss';
import 'react-responsive-pagination/themes/minimal.css';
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
import {ReactElement, ReactNode} from "react";
import {Inter} from 'next/font/google'
import Router from "next/router";
import {Provider} from "react-redux";
import {store} from '@/store/makeStore';
import PopupProvider from "@/UI/Popup/PopupProvider";

const inter = Inter({subsets: ['latin']});
i18n.use(initReactI18next)
    .init({
        lng: "en",
        detection: {
            // open and from where user language should be detected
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
    },
    getLayout?: (page: ReactElement) => ReactNode,
} & AppProps & any;

function MyApp({Component, ...rest}: INextPageWithLayout) {
    Router.events.on('routeChangeStart', () => NProgress.start());
    Router.events.on('routeChangeComplete', () => NProgress.done());
    Router.events.on('routeChangeError', () => NProgress.done());
    const getLayout = Component.getLayout ?? ((page: NextPage) => page);
    return (
        <Provider store={store}>
            <div className={inter.className}>
                <I18nextProvider i18n={i18n}>
                    <PopupProvider>
                        {getLayout(
                            <Component {...rest} />
                        )}
                    </PopupProvider>
                </I18nextProvider>
                <ToastContainer
                    newestOnTop={false}
                    position="top-right"
                    limit={1}
                    hideProgressBar={true}
                    autoClose={1}
                    closeOnClick={false}
                />
            </div>
        </Provider>
    )
}

export default MyApp;
