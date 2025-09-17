import {settingCurrencyApi} from "@/services/api/settingCurrencyApi";

const useSettingCurrencyApi = () => {
    return settingCurrencyApi.endpoints;
};

export default useSettingCurrencyApi;