import {groupTransactionApi} from "@/services/api/groupTransactionApi";

const useAccountTransactionApi = () => {
    return groupTransactionApi.endpoints;
};

export default useAccountTransactionApi;