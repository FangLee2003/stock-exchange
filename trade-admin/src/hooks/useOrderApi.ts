import {orderApi} from "@/services/api/orderApi";

const useOrderApi = () => {
    return orderApi.endpoints;
};

export default useOrderApi;