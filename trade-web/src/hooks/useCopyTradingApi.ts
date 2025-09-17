import { copyTradingApi} from "@/services/api/copyTradingApi";

const useTreeIbApi = () => {
    return copyTradingApi.endpoints;
}
export default useTreeIbApi;
