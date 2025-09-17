import {authApi} from "@/services/api/authApi";

const useAuthApi = () => {
    return authApi.endpoints
};

export default useAuthApi;
