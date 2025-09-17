import io from "socket.io-client";

const routerConfig = ["/", "/verify-kyc"]

export const createEnhancer: any = (createStore: any) => (
    reducer: any,
    initialState: any,
    enhancer: any
) => {
    const monitoredReducer = (state: any, action: any) => {
        let newState = state;
        newState = reducer(state, action);
        return newState
    }
    return createStore(monitoredReducer, initialState, enhancer);
}
