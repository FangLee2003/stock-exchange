import React from 'react';
import styles from "@/container/GoTrade/Layout/Layout.module.scss";
import ReactTab from "@/UI/Tab/ReactTab";
import TabTitle from "@/UI/Tab/Title";
import BoxForm from "@/components/BoxForm";
import SearchSymbol from "@/components/GoTrade/SearchSymbol";
import TabPanel from "@/UI/Tab/Panel";
import AssetFavouriteTable from "@/components/GoTrade/tables/AssetFavouriteTable";
import AssetClassTable from "@/components/GoTrade/tables/AssetClassTable";
import {tabSymbol} from "@/config/constant";
import * as yup from "yup";
import {useRouter} from "next/router";

const HomeSection = () => {
    const schema = yup.object().shape({
        search: yup.string()
    });
    return (
        <aside className={styles["l-main--left"]}>
            <div className={styles["l-main--container"]}>
                <ReactTab initial={tabSymbol[0]}>
                    <div className={"space-y-3"}>
                        <div className="w-full pt-3 flex gap-2 items-center">
                            <nav className="w-3/5 flex border-gray-300">
                                {tabSymbol.map((item: any, index: number) => {
                                    return (
                                        <TabTitle key={index} title={item.title} item={item}
                                                  className={"w-2/3 p-1 text-center text-[12px] max_xs:text-[10px] border-b-2"}
                                                  classNameActive={"border-primary"}/>
                                    )
                                })}
                            </nav>
                            <BoxForm schema={schema}>
                                <SearchSymbol/>
                            </BoxForm>
                        </div>
                    </div>
                    <div className={styles["l-main--left-asset"]}>
                        <TabPanel item={tabSymbol[0]}>
                            <AssetClassTable/>
                        </TabPanel>
                        <TabPanel item={tabSymbol[1]}>
                            <AssetFavouriteTable/>
                        </TabPanel>
                    </div>
                </ReactTab>
            </div>
        </aside>
    );
};

export default HomeSection;
