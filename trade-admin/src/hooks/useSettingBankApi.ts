import {settingBankApi} from "@/services/api/settingBankApi";

const useSettingBankApi = () => {
    return settingBankApi.endpoints;
};

export default useSettingBankApi;