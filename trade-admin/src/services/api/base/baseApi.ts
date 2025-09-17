import {createApi} from '@reduxjs/toolkit/query/react';
import {baseQuery} from "@/services/api/base/baseQuery";

export const tagTypes = ['Customer', 'AccountTransaction', 'GroupTransaction', 'VerifyKYC', 'Finance', 'GroupSymbol', 'Symbol', 'IB', 'Master', "Order", 'SettingBank', 'SettingCurrency', 'VerifyKYC', 'SettingUsdt', "Param", "TreeIb"] as const;
export const baseApi = createApi({
    reducerPath: 'api',
    baseQuery: baseQuery,
    tagTypes: tagTypes,
    refetchOnFocus: true,
    refetchOnMountOrArgChange: true,
    endpoints: (builder) => ({}),
});
