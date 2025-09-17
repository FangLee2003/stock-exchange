import React, {HTMLAttributes} from "react";
import Header from "@/container/Web/Layout/Header";
import Footer from "@/container/Web/Layout/Footer";
import styles from './Layout.module.scss';

export default function Layout({children, bodyStyle = "", ...props}: HTMLAttributes<HTMLDivElement> & {
    bodyStyle?: string
}) {

    return (
        <div className={`${styles["l-html"]} ${bodyStyle}`}>
            <Header/>
            <main className={styles["l-main"]}  {...props}>{children}</main>
            <Footer/>
        </div>
    )
}
