import {groupSymbolApi} from "@/services/api/groupSymbolApi";

const useGroupSymbolApi = () => {
    return groupSymbolApi.endpoints;
};

export default useGroupSymbolApi;