import {accountTransactionApi} from "@/services/api/accountTransactionApi";

const useAccountTransactionApi = () => {
    return accountTransactionApi.endpoints;
};

export default useAccountTransactionApi;