import useGetStore from "@/hooks/useGetStore";
import {selectAccountTransactions} from "@/services/reducers/userReducer";
import useService from "@/hooks/useService";
import AccountTabs from "@/components/Account/Tabs";
import AccountCarousel from "@/components/Account/Carousel";
import AccountCard from "@/components/Account/Card";
import styles from "@/components/Account/Account.module.scss";
import {useMemo} from "react";
import get from "lodash.get";

function AccountHome(props: any) {
    const data: any = useGetStore(selectAccountTransactions);
    const {translate, router} = useService();
    const type = useMemo(() => get(router, 'query.type') || 'live', [get(router, 'query.type')]);
    const groups = useMemo(() => data && data.filter((item: any) => item.groupType.toLowerCase() === type) || [], [data, type]);
    const tab_titles = [
        {
            id: "live",
            text: "live"
        },
        {
            id: "demo",
            text: "demo"
        },
    ];

    function goToNewAccount() {
        router.push({
            pathname:"/account/addition",
            query:{
                type,
            }
        },"/account/addition")
    }

    return (
        <div className={styles["p-account-home"]}>
            <label
                className='block text-[30px] text-white font-bold uppercase my-4'>{translate.user('account.accounts')}</label>
            <AccountTabs tab_titles={tab_titles}>
                <div className='w-full px-1'>
                    <AccountCarousel length={groups.length}>
                        {groups.map((item: any, index: number) => {
                            return (
                                <AccountCard key={item.id} item={item}/>
                            )
                        })}
                        <div
                            onClick={goToNewAccount}
                            className={`${styles["c-card-container"]} max_sm:h-[330px]`}>
                            <div
                                className='flex flex-col justify-center items-center gap-4 w-full h-full'>
                                <button
                                    className='flex items-center justify-center bg-primary w-10 h-10 text-3xl rounded-full'>+
                                </button>
                                <p className={"uppercase"}>{translate.user('account.addNewAccount')}</p>
                            </div>
                        </div>
                    </AccountCarousel>
                </div>
            </AccountTabs>
        </div>
    )
}

export default AccountHome;
