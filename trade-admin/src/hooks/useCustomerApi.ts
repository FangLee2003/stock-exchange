import {customerApi} from "@/services/api/customerApi";

const useCustomerApi = () => {
    return customerApi.endpoints;
};

export default useCustomerApi;