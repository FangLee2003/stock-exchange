import useGetStore from "@/hooks/useGetStore";
import {selectCurrentToken} from "@/services/reducers/userReducer";
import {authApi} from "@/services/api/authApi";

const UseUserApi = () => {
    // API
    const token = useGetStore(selectCurrentToken);

    return {
        token,
        ...authApi.endpoints
    }
};

export default UseUserApi;
