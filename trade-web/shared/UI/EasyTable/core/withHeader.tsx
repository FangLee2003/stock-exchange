import React, {ReactNode} from "react";
import {ITableHeaderProps} from "@/types/ITable";

const withHeader = (WrappedComponent: (props: ITableHeaderProps) => ReactNode) => {
    // eslint-disable-next-line react/display-name
    return class extends React.Component<any, any> {
        constructor(props: ITableHeaderProps) {
            super(props);
            this.state = {}
        }

        componentWillUnmount() {
        }

        componentDidMount() {
        }

        render() {
            // @ts-ignore
            return <WrappedComponent {...this.props} />;
        }
    };
};

export default withHeader;
