const routerConfig = ["/", "/verify-kyc"]

export const createTableEnhancer: any = (createStore: any) => (
    reducer: any,
    initialState: any,
    enhancer: any
) => {
    const monitoredReducer = (state: any, action: any) => {
        let newState = state;
        newState = reducer(state, action);
        // if (Router.router) {
        //     // @ts-ignore
        //     const slice: Slice = routerConfig.includes(action.type) ? getSlice(action.type) : getSlice(Router.pathname);
        //     if (slice?.name && newState[`${slice.name}`] === undefined) {
        //         newState[`${slice.name}`] = slice.reducer(state?.[`${slice.name}`], action);
        //     }
        // }
        return newState
    }
    return createStore(monitoredReducer, initialState, enhancer);
}
