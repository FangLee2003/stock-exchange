import {symbolApi} from "@/services/api/symbolApi";

const useSymbolApi = () => {
    return symbolApi.endpoints;
};

export default useSymbolApi;