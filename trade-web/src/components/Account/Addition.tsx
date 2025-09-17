import React, {useMemo} from 'react';
import useGetStore from "@/hooks/useGetStore";
import {selectGroup} from "@/services/reducers/accountReducer";
import {FormProvider, useForm} from "react-hook-form";
import AccountTabs from "@/components/Account/Tabs";
import AccountCarousel from "@/components/Account/Carousel";
import AccountFormWithAddition from "@/components/Account/Form/WithAddition";
import styles from "@/components/Account/Account.module.scss";
import useService from "@/hooks/useService";
import get from "lodash.get";
import useAccountApi from "@/hooks/useAccountApi";

const AccountAddition = () => {
    const data: any = useGetStore(selectGroup);
    const {getListGroup} = useAccountApi();
    // @ts-ignore
    const {isFetching} = getListGroup.useQuery("");
    const {router} = useService();
    const type = useMemo(() => get(router, 'query.type') || 'live', [get(router, 'query.type')]);
    const groups = useMemo(() => data.filter((item: any) => item.type.toLowerCase() === type) || [], [data, type])
    const methods = useForm<any>({
        defaultValues: {},
    });

    const tab_titles = [
        {
            id: "live",
            text: "LIVE"
        },
        {
            id: "demo",
            text: "DEMO"
        }
    ]

    return (
        <FormProvider {...methods}>
            <div className={styles["p-account-home"]}>
                <label className='block text-[30px] text-white font-bold uppercase my-4'>Offers</label>
                <AccountTabs tab_titles={tab_titles}>
                    <div className='w-full'>
                        <AccountCarousel length={groups.length}>
                            {groups.map((item: any, index: number) => {
                                return (
                                    <AccountFormWithAddition key={item.id} item={item}/>
                                )
                            })}
                        </AccountCarousel>
                    </div>
                </AccountTabs>
            </div>
        </FormProvider>
    );
};

export default AccountAddition;
