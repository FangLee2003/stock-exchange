import React from "react";

interface IService {
    init: () => PVoid;
}

export type PVoid = Promise<void>;
export type AnyObj = Record<string, unknown>;
export type PureFunc = () => void;
export type PureFuncAsync = () => PVoid;
export type PureFuncArgAsync<T> = (value?: T) => PVoid;
export type PureFuncArg<T> = (value?: T) => void;
export type ReactEvent = React.MouseEvent<any>
export type ReactFCWithChildren<T> = React.FC<React.PropsWithChildren<T>>

export * from "./auth"

export * from "./auth"
export * from "./profile"