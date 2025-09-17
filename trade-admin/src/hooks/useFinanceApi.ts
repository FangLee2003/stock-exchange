import {financeApi} from "@/services/api/financeApi";

const useFinanceApi = () => {
    return financeApi.endpoints;
};

export default useFinanceApi;