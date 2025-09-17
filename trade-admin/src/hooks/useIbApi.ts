import {ibApi} from "@/services/api/ibApi";

const useIbApi = () => {
    return ibApi.endpoints;
};

export default useIbApi;