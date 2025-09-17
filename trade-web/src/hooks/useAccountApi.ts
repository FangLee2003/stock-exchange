import {accountApi} from "@/services/api/accountApi";

const useAccountApi = () => {
    return accountApi.endpoints;
};

export default useAccountApi;