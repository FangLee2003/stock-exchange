import React, {useEffect, useMemo} from 'react';
import useUserApi from "@/hooks/useUserApi";
import useService from "@/hooks/useService";
import get from "lodash.get";
import {InputField} from "@/Fields/InputField";
import pick from "lodash.pick";
import useGetStore from "@/hooks/useGetStore";
import styles from '../User.module.scss'
import {selectAccountTransactions, selectUserBasic, setUserBasic} from '@/services/reducers/userReducer';
import useFormService from "@/hooks/useFormService";
import ImagePlacerHolder from "@/UI/ImagePlacerHolder";
import Link from "@/UI/Link";
import {ITransactionAccount} from "@/types/account";
import ShowBox from "@/components/User/Profile/ShowBox";
import Button from "@/UI/Button";
import {cloneObject} from "@/utils/help";

const UserProfileTop = () => {
    const {uploadAvatar, updateBasicUser} = useUserApi();
    const user = useGetStore(selectUserBasic);
    const transaction = useGetStore(selectAccountTransactions);
    // @ts-ignore
    const lives = useMemo(() => transaction ? transaction.filter((item: any) => item.groupType === 'LIVE') : [], [transaction]);
    const {translate, callApi, dispatch} = useService();
    const {formState: {isSubmitting, errors}, values, handleSubmit, reset} = useFormService();
    const callBack = async (args: any) => {
        let res = await callApi(() => {
            return uploadAvatar.initiate({url: pick(args, 'url').url})
        });
        if (res?.status) {
            // @ts-ignore
            dispatch(setUserBasic({linkAvatar: pick(args, 'url').url}));
        }
    }

    const changeBasicProfile = async (payload: any) => {
        let {status, notify} = await callApi(() => {
            return updateBasicUser.initiate(cloneObject({
                "fullName": payload.name,
                "phone": payload.phoneNumber
            }))
        });
        notify();
    }
    useEffect(() => {
        reset(user);
    }, [user])
    return (
        <div>
            <div className={`${styles["top-tool"]} ${styles.box}`}>
                <ImagePlacerHolder value={get(user, 'linkAvatar')} defaultValue={'/avatar.jpg'}
                                   className={"w-20 h-20"}/>
                <div className='flex flex-col justify-center max_sm:items-center mt-2 sm:ml-4'>
                    <h1 className='font-bold uppercase mb-1 text-black'>{get(values, 'name')}</h1>
                    <div className={"flex flex-wrap space-x-2"}>
                        <label
                            htmlFor={"replace_avatar"}
                            role={"button"}
                            itemType={"button"}
                        >
                            <div className={styles["top-tool-action--primary"]}>
                                {translate.user("profile.replaceProfileImage")}
                            </div>
                        </label>
                        {/*// @ts-ignore*/}
                        <Link url={"/user/change-password"} disabled={isSubmitting}
                              className={styles["top-tool-action--secondary"]}
                              type={"button"}>
                            {translate.user("profile.changePassword")}
                        </Link>

                        <div className={"hidden"}>
                            <InputField
                                name="replace_avatar"
                                type="file"
                                accept="image/*"
                                callBack={callBack}
                            />
                        </div>
                    </div>
                </div>
            </div>

            <div className={`${styles["top-basic-information"]} ${styles.box}`}>
                <form onSubmit={handleSubmit(changeBasicProfile)}>
                    <ShowBox isShow={false} title={<h1
                        className='font-medium col-span-2 mb-0'>{translate.user("profile.basicInformation")}</h1>}>
                        <div className={"h-[250px]"}>
                            <div className={styles["top-basic-information--item-wrapper"]}>
                                <div className="w-full">
                                    <InputField
                                        label={"name"}
                                        name="name"
                                        required
                                    />
                                </div>
                                <div className="w-full">
                                    <InputField
                                        label={"phone"}
                                        name="phoneNumber"
                                    />
                                </div>
                                <div className="w-full">
                                    <InputField
                                        disabled={true}
                                        label={"email"}
                                        name="email"
                                    />
                                </div>
                            </div>
                            <Button isLoading={isSubmitting} type={"submit"}
                                    className={`${styles["button--update"]} !mx-0 mt-3`}>
                                {translate.user("profile.update")}
                            </Button>
                        </div>
                    </ShowBox>
                </form>
            </div>
            <div className={styles.box}>
                <ShowBox title={<h1>{translate.user("profile.top.accountTradingTotal", {count: lives.length})}</h1>}>
                    <div className={styles["top-transaction-information"]}>
                        {lives.map((item: ITransactionAccount) => {
                            const {
                                id,
                                groupType,
                                transactionAccount,
                                credit,
                                margin,
                                balance,
                                equity,
                                currency,
                                forWithdrawal
                            } = item;
                            return (
                                <div key={id} className={styles["top-transaction-information--item-wrapper"]}>
                                    <div className={styles["top-transaction-information--item"]}>
                                        <div className={"flex justify-between"}>
                                            <div className={styles["top-transaction-information--item-info"]}>
                                                <p>{translate.user("account.account")}</p>
                                                <span
                                                    className={styles["top-transaction-information--item-info-account-number"]}>{transactionAccount}</span>
                                            </div>
                                            <div className={styles["p-account-detail__container--header"]}>
                                                <label>{groupType}</label>
                                            </div>
                                        </div>
                                        <hr/>
                                        <div className={styles["top-transaction-information--item-info"]}>
                                            <p>{translate.user("account.balance")}</p>
                                            <span>{balance || 0} {currency}</span>
                                        </div>
                                        <div className={styles["top-transaction-information--item-info"]}>
                                            <p>{translate.user("account.equity")}</p>
                                            <span>{equity || 0} {currency}</span>
                                        </div>
                                        <div className={styles["top-transaction-information--item-info"]}>
                                            <p>{translate.user("account.margin")}</p>
                                            <span>{Math.abs(margin) || 0} {currency}</span>
                                        </div>
                                        <div className={styles["top-transaction-information--item-info"]}>
                                            <p>{translate.user("account.credit")}</p>
                                            <span>{credit || 0} {currency}</span>
                                        </div>
                                        <div className={styles["top-transaction-information--item-info"]}>
                                            <p>{translate.user("account.forWithdrawal")}</p>
                                            <span>{forWithdrawal || 0} {currency}</span>
                                        </div>
                                    </div>
                                </div>
                            )
                        })}

                    </div>
                </ShowBox>
            </div>
        </div>
    );
};

export default UserProfileTop;
