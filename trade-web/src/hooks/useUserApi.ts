import {userApi,} from "@/services/api/userApi";
import useGetStore from "@/hooks/useGetStore";
import {selectCurrentToken} from "@/services/reducers/userReducer";

const UseUserApi = () => {
    const token = useGetStore(selectCurrentToken);
    return {
        token,
        ...userApi.endpoints,
    }
};

export default UseUserApi;